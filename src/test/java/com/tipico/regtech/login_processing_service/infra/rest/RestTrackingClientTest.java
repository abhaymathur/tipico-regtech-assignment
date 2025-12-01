package com.tipico.regtech.login_processing_service.infra.rest;

import com.tipico.regtech.login_processing_service.port.TrackingClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestTrackingClientTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private reactor.core.publisher.Mono<ResponseEntity<Void>> mono;

    private TrackingClient trackingClient;

    @BeforeEach
    void setUp() {
        // Stub the common WebClient chain:
        // webClient.post().uri(...).retrieve().toBodilessEntity() -> mono
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(mono);

        // Build properties similar to YAML
        var baseUrl = "http://dummy"; // ignored by this test, WebClient is mocked
        var apiVersion = "v1";
        var loginPath = "/api/trackLogin/{customerId}";
        var username = "test-user";
        var password = "test-pass";
        var retryProps = new TrackingServiceProperties.RetryProperties(3); // 3 retries → 4 attempts total

        var properties = new TrackingServiceProperties(
                baseUrl,
                apiVersion,
                loginPath,
                retryProps,
                username,
                password
        );

        trackingClient = new RestTrackingClient(webClient, properties);
    }

    @Test
    void trackCustomerLogin_shouldReturnTrue_onFirstSuccessfulCall() {
        // given
        var customerId = UUID.randomUUID();
        var expectedPath = "/v1/api/trackLogin/" + customerId;

        // First (and only) attempt returns 200
        when(mono.block()).thenReturn(ResponseEntity.ok().build());

        // when
        var result = trackingClient.trackCustomerLogin(customerId);

        // then
        assertThat(result).isTrue();

        // verify the chain was called once with correct path
        verify(webClient, times(1)).post();
        verify(requestBodyUriSpec, times(1)).uri(expectedPath);
        verify(requestBodyUriSpec, times(1)).retrieve();
        verify(responseSpec, times(1)).toBodilessEntity();
        verify(mono, times(1)).block();
    }

    @Test
    void trackCustomerLogin_shouldRetryConfiguredNumberOfTimes_andReturnFalse_onPersistentFailure() {
        // given
        var customerId = UUID.randomUUID();
        var expectedPath = "/v1/api/trackLogin/" + customerId;

        // All attempts return 500
        ResponseEntity<Void> failureResponse = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        when(mono.block())
                .thenReturn(failureResponse)
                .thenReturn(failureResponse)
                .thenReturn(failureResponse)
                .thenReturn(failureResponse); // 4 attempts: 1 + 3 retries

        // when
        var result = trackingClient.trackCustomerLogin(customerId);

        // then
        assertThat(result).isFalse();

        // Verify we attempted 4 times
        verify(webClient, times(4)).post();
        verify(requestBodyUriSpec, times(4)).uri(expectedPath);
        verify(mono, times(4)).block();
    }

    @Test
    void trackCustomerLogin_shouldSucceed_ifLaterRetryGetsSuccessfulResponse() {
        // given
        var customerId = UUID.randomUUID();
        var expectedPath = "/v1/api/trackLogin/" + customerId;

        ResponseEntity<Void> failureResponse = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        ResponseEntity<Void> successResponse = ResponseEntity.ok().build();

        // First 2 attempts fail, 3rd attempt succeeds
        when(mono.block())
                .thenReturn(failureResponse)
                .thenReturn(failureResponse)
                .thenReturn(successResponse);

        // when
        var result = trackingClient.trackCustomerLogin(customerId);

        // then
        assertThat(result).isTrue();

        // Verify the path was used each time, and block called 3 times
        verify(webClient, times(3)).post();
        verify(requestBodyUriSpec, times(3)).uri(expectedPath);
        verify(mono, times(3)).block();
    }
}
