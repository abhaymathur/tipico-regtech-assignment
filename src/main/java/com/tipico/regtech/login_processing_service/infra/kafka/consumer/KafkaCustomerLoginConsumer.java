package com.tipico.regtech.login_processing_service.infra.kafka.consumer;

import com.tipico.regtech.login_processing_service.application.LoginProcessingService;
import com.tipico.regtech.login_processing_service.config.KafkaProperties;
import com.tipico.regtech.login_processing_service.domain.CustomerLoginEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka inbound adapter that listens to the "customer-login" topic
 * and hands messages over to the core LoginProcessingService.
 */
@Component
public class KafkaCustomerLoginConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaCustomerLoginConsumer.class);

    private final LoginProcessingService loginProcessingService;
    private final KafkaProperties kafkaProperties;

    public KafkaCustomerLoginConsumer(LoginProcessingService loginProcessingService,
                                      KafkaProperties kafkaProperties) {
        this.loginProcessingService = loginProcessingService;
        this.kafkaProperties = kafkaProperties;
    }

    /**
     * Kafka listener method – Spring Kafka wires this up to the consumer topic.
     * topics:
     *   - taken from app.kafka.topics.consumer.customer-login
     * groupId:
     *   - taken from spring.kafka.consumer.group-id
     */
    @KafkaListener(
            topics = "${app.kafka.topics.consumer.customer-login}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onMessage(CustomerLoginMessage message) {
        var topic = kafkaProperties.topics().consumer().customerLogin();

        log.info("Received customer login message from Kafka: topic={}, messageId={}, customerId={}, client={}",
                topic, message.messageId(), message.customerId(), message.client());

        var event = toDomainEvent(message);

        // Delegate to application service
        loginProcessingService.process(event);
    }

    /**
     * Map the Kafka DTO to the domain event.
     */
    private CustomerLoginEvent toDomainEvent(CustomerLoginMessage msg) {
        return new CustomerLoginEvent(
                msg.messageId(),
                msg.customerId(),
                msg.username(),
                msg.client(),
                msg.timestamp(),
                msg.customerIp()
        );
    }
}
