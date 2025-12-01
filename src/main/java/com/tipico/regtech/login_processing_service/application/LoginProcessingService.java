package com.tipico.regtech.login_processing_service.application;

import com.tipico.regtech.login_processing_service.domain.CustomerLoginEvent;
import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;
import com.tipico.regtech.login_processing_service.domain.RequestResult;
import com.tipico.regtech.login_processing_service.port.LoginTrackingResultPublisher;
import com.tipico.regtech.login_processing_service.port.LoginTrackingResultRepository;
import com.tipico.regtech.login_processing_service.port.TrackingClient;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class LoginProcessingService implements LoginProcessor {

    private final TrackingClient trackingClient;
    private final LoginTrackingResultRepository repository;
    private final LoginTrackingResultPublisher publisher;

    public LoginProcessingService(TrackingClient trackingClient,
                                  LoginTrackingResultRepository repository,
                                  LoginTrackingResultPublisher publisher) {
        this.trackingClient = trackingClient;
        this.repository = repository;
        this.publisher = publisher;
    }

    @Override
    public LoginTrackingResult process(CustomerLoginEvent event) {
        // 1. Idempotency
        Optional<LoginTrackingResult> existing =
                repository.findByMessageId(event.getMessageId());
        if (existing.isPresent()) {
            return existing.get();
        }

        // 2. Call external tracking service
        boolean success = trackingClient.trackCustomerLogin(event.getCustomerId());

        RequestResult result = success
                ? RequestResult.SUCCESSFUL
                : RequestResult.UNSUCCESSFUL;

        // 3. Build result
        LoginTrackingResult trackingResult = new LoginTrackingResult(
                event.getMessageId(),
                event.getCustomerId(),
                event.getUsername(),
                event.getClient(),
                event.getTimestamp(),
                event.getCustomerIp(),
                result
        );

        // 4. Persist
        LoginTrackingResult saved = repository.save(trackingResult);

        // 5. Publish
        publisher.publish(saved);

        return saved;
    }
}
