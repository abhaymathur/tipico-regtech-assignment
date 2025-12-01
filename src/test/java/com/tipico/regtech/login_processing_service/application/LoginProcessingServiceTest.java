package com.tipico.regtech.login_processing_service.application;

import com.tipico.regtech.login_processing_service.domain.ClientType;
import com.tipico.regtech.login_processing_service.domain.CustomerLoginEvent;
import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;
import com.tipico.regtech.login_processing_service.domain.RequestResult;
import com.tipico.regtech.login_processing_service.port.LoginTrackingResultPublisher;
import com.tipico.regtech.login_processing_service.port.LoginTrackingResultRepository;
import com.tipico.regtech.login_processing_service.port.TrackingClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginProcessingServiceTest {

    @Mock
    private TrackingClient trackingClient;

    @Mock
    private LoginTrackingResultRepository repository;

    @Mock
    private LoginTrackingResultPublisher publisher;

    @InjectMocks
    private LoginProcessingService loginProcessService;

    @Captor
    private ArgumentCaptor<LoginTrackingResult> resultCaptor;

    private UUID messageId;
    private UUID customerId;
    private ClientType client;
    private Instant timestamp;
    private String username;
    private String customerIp;

    @BeforeEach
    void setUp() {
        messageId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        client = ClientType.WEB;
        timestamp = Instant.now();
        username = "abhay.mathur";
        customerIp = "192.168.0.1";
    }

    private CustomerLoginEvent createEvent() {
        return new CustomerLoginEvent(messageId, customerId, username, client, timestamp, customerIp);
    }

    @Test
    void process_shouldStoreAndPublishSuccessfulResult_whenTrackingSucceeds() {
        CustomerLoginEvent event = createEvent();

        // repository says: not processed before
        when(repository.findByMessageId(messageId)).thenReturn(Optional.empty());

        // tracking client says: success
        when(trackingClient.trackCustomerLogin(customerId)).thenReturn(true);

        // repository.save returns the same object for simplicity
        when(repository.save(any(LoginTrackingResult.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        LoginTrackingResult result = loginProcessService.process(event);

        // then
        assertThat(result.getRequestResult()).isEqualTo(RequestResult.SUCCESSFUL);
        assertThat(result.getMessageId()).isEqualTo(messageId);
        assertThat(result.getCustomerId()).isEqualTo(customerId);
        assertThat(result.getClient()).isEqualTo(client);
        assertThat(result.getTimestamp()).isEqualTo(timestamp);

        // verify interactions
        verify(repository).findByMessageId(messageId);
        verify(trackingClient).trackCustomerLogin(customerId);
        verify(repository).save(resultCaptor.capture());
        verify(publisher).publish(any(LoginTrackingResult.class));

        LoginTrackingResult saved = resultCaptor.getValue();
        assertThat(saved.getRequestResult()).isEqualTo(RequestResult.SUCCESSFUL);
    }

    @Test
    void process_shouldStoreAndPublishUnsuccessfulResult_whenTrackingFails() {
        CustomerLoginEvent event = createEvent();

        when(repository.findByMessageId(messageId)).thenReturn(Optional.empty());
        when(trackingClient.trackCustomerLogin(customerId)).thenReturn(false);
        when(repository.save(any(LoginTrackingResult.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        LoginTrackingResult result = loginProcessService.process(event);

        // then
        assertThat(result.getRequestResult()).isEqualTo(RequestResult.UNSUCCESSFUL);

        verify(repository).findByMessageId(messageId);
        verify(trackingClient).trackCustomerLogin(customerId);
        verify(repository).save(any(LoginTrackingResult.class));
        verify(publisher).publish(any(LoginTrackingResult.class));
    }

    @Test
    void process_shouldReturnExistingResult_andNotCallExternalSystems_whenAlreadyProcessed() {
        CustomerLoginEvent event = createEvent();

        LoginTrackingResult existing = new LoginTrackingResult(
                messageId,
                customerId,
                username,
                client,
                timestamp,
                customerIp,
                RequestResult.SUCCESSFUL
        );

        when(repository.findByMessageId(messageId)).thenReturn(Optional.of(existing));

        // when
        LoginTrackingResult result = loginProcessService.process(event);

        // then
        assertThat(result).isSameAs(existing);

        // verify NO external calls
        verify(repository).findByMessageId(messageId);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(trackingClient);
        verifyNoInteractions(publisher);
    }


}
