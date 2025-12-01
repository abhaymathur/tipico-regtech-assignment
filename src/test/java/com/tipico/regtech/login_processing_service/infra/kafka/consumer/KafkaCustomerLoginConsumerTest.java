package com.tipico.regtech.login_processing_service.infra.kafka.consumer;

import com.tipico.regtech.login_processing_service.application.LoginProcessingService;
import com.tipico.regtech.login_processing_service.config.KafkaProperties;
import com.tipico.regtech.login_processing_service.domain.ClientType;
import com.tipico.regtech.login_processing_service.domain.CustomerLoginEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaCustomerLoginConsumerTest {

    @Mock
    private LoginProcessingService loginProcessingService;

    @Test
    void onMessage_shouldMapMessageToDomainEvent_andDelegateToService() {
        // given
        var producer = new KafkaProperties.Topics.Producer("login-tracking-result-topic");
        var consumer = new KafkaProperties.Topics.Consumer("customer-login-topic");
        var topics = new KafkaProperties.Topics(producer, consumer);
        var kafkaProperties = new KafkaProperties(topics);

        var consumerAdapter = new KafkaCustomerLoginConsumer(loginProcessingService, kafkaProperties);

        var messageId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var username = "abhay.mathur";
        var client = ClientType.WEB;
        var timestamp = Instant.now();
        var customerIp = "10.0.0.1";

        var kafkaMessage = new CustomerLoginMessage(
                messageId,
                customerId,
                username,
                client,
                timestamp,
                customerIp
        );

        // when
        consumerAdapter.onMessage(kafkaMessage);

        // then
        var eventCaptor = ArgumentCaptor.forClass(CustomerLoginEvent.class);
        verify(loginProcessingService).process(eventCaptor.capture());

        var event = eventCaptor.getValue();
        assertThat(event.getMessageId()).isEqualTo(messageId);
        assertThat(event.getCustomerId()).isEqualTo(customerId);
        assertThat(event.getUsername()).isEqualTo(username);
        assertThat(event.getClient()).isEqualTo(client);
        assertThat(event.getTimestamp()).isEqualTo(timestamp);
        assertThat(event.getCustomerIp()).isEqualTo(customerIp);
    }
}

