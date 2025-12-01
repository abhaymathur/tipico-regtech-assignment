package com.tipico.regtech.login_processing_service.infra.rest;

import com.tipico.regtech.login_processing_service.port.TrackingClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Component
public class RestTrackingClient implements TrackingClient {

    private static final Logger log = LoggerFactory.getLogger(RestTrackingClient.class);

    private final WebClient webClient;
    private final TrackingServiceProperties properties;
    private final RetryTemplate retryTemplate;

    public RestTrackingClient(WebClient trackingWebClient,
                              TrackingServiceProperties properties) {
        this.webClient = trackingWebClient;
        this.properties = properties;
        this.retryTemplate = buildRetryTemplate(properties);
    }

    /**
     *   max-retries (yaml) = number of retries AFTER the initial attempt
     *   total attempts      = 1 initial + max-retries
     */
    private RetryTemplate buildRetryTemplate(TrackingServiceProperties props) {
        var retryProps = props.retry();

        int totalAttempts = retryProps.maxRetries() + 1; // initial + configured retries
        var retryPolicy = new SimpleRetryPolicy(totalAttempts);

        var template = new RetryTemplate();
        template.setRetryPolicy(retryPolicy);

        return template;
    }

    @Override
    public boolean trackCustomerLogin(UUID customerId) {
        // Build full path from config:
        // Example: /v1/api/trackLogin/{customerId}
        var path = "/" + properties.apiVersion()
                + properties.loginPath().replace("{customerId}", customerId.toString());

        try {
            return retryTemplate.execute(context -> {
                var attempt = context.getRetryCount() + 1;

                log.info("Calling tracking service: customerId={}, attempt={}", customerId, attempt);

                var response = webClient.post()
                        .uri(path)
                        .retrieve()
                        .toBodilessEntity()
                        .block();

                if (response != null && response.getStatusCode().is2xxSuccessful()) {
                    log.info("Tracking succeeded for customerId={} on attempt={}", customerId, attempt);
                    return true;
                }

                log.warn("Tracking returned non-2xx for customerId={}, status={}, attempt={}",
                        customerId,
                        response != null ? response.getStatusCode() : null,
                        attempt);

                // Non-2xx is considered a failure → trigger retry
                throw new RuntimeException("Tracking API returned non-2xx status");
            });

        } catch (Exception ex) {
            // All attempts (initial + retries) exhausted
            log.error("Tracking FAILED for customerId={} after {} retries ({} total attempts)",
                    customerId,
                    properties.retry().maxRetries(),
                    properties.retry().maxRetries() + 1,
                    ex);

            return false;
        }
    }
}
