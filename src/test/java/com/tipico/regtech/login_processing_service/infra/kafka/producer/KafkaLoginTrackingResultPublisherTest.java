package com.tipico.regtech.login_processing_service.infra.kafka.producer;

import com.tipico.regtech.login_processing_service.config.KafkaProperties;
import com.tipico.regtech.login_processing_service.domain.ClientType;
import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;
import com.tipico.regtech.login_processing_service.domain.RequestResult;
import com.tipico.regtech.login_processing_service.port.LoginTrackingResultPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaLoginTrackingResultPublisherTest {

    @Mock
    private KafkaTemplate<String, LoginTrackingResultMessage> kafkaTemplate;

    @Test
    void publish_shouldSendMappedMessageToConfiguredTopic() {
        // given
        var topicName = "login-tracking-result-topic";

        // Build KafkaProperties matching the new nested structure:
        var producer = new KafkaProperties.Topics.Producer(topicName);
        var consumer = new KafkaProperties.Topics.Consumer("customer-login-topic");
        var topics = new KafkaProperties.Topics(producer, consumer);
        var kafkaProperties = new KafkaProperties(topics);

        LoginTrackingResultPublisher publisher =
                new KafkaLoginTrackingResultPublisher(kafkaTemplate, kafkaProperties);

        var messageId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var username = "abhay.mathurx";
        var client = ClientType.ANDROID;
        var timestamp = Instant.now();
        var customerIp = "192.168.0.1";
        var requestResult = RequestResult.SUCCESSFUL;

        var result = new LoginTrackingResult(
                messageId,
                customerId,
                username,
                client,
                timestamp,
                customerIp,
                requestResult
        );

        // when
        publisher.publish(result);

        // then
        var topicCaptor = ArgumentCaptor.forClass(String.class);
        var keyCaptor = ArgumentCaptor.forClass(String.class);
        var messageCaptor = ArgumentCaptor.forClass(LoginTrackingResultMessage.class);

        verify(kafkaTemplate).send(topicCaptor.capture(), keyCaptor.capture(), messageCaptor.capture());

        var sentTopic = topicCaptor.getValue();
        var sentKey = keyCaptor.getValue();
        var sentMessage = messageCaptor.getValue();

        assertThat(sentTopic).isEqualTo(topicName);
        assertThat(sentKey).isEqualTo(messageId.toString());

        // Verify mapping from domain → Kafka DTO
        assertThat(sentMessage.messageId()).isEqualTo(messageId);
        assertThat(sentMessage.customerId()).isEqualTo(customerId);
        assertThat(sentMessage.username()).isEqualTo(username);
        assertThat(sentMessage.client()).isEqualTo(client);
        assertThat(sentMessage.timestamp()).isEqualTo(timestamp);
        assertThat(sentMessage.customerIp()).isEqualTo(customerIp);
        assertThat(sentMessage.requestResult()).isEqualTo(requestResult);
    }
}

