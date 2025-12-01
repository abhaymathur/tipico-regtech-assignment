package com.tipico.regtech.login_processing_service.infra.kafka.producer;

import com.tipico.regtech.login_processing_service.config.KafkaProperties;
import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;
import com.tipico.regtech.login_processing_service.port.LoginTrackingResultPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka adapter that publishes login tracking results to the configured topic.
 *
 * Domain code depends only on the LoginTrackingResultPublisher port;
 * this class is the Kafka-specific implementation (outbound adapter).
 */
@Component
public class KafkaLoginTrackingResultPublisher implements LoginTrackingResultPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaLoginTrackingResultPublisher.class);

    private final KafkaTemplate<String, LoginTrackingResultMessage> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    public KafkaLoginTrackingResultPublisher(
            KafkaTemplate<String, LoginTrackingResultMessage> kafkaTemplate,
            KafkaProperties kafkaProperties
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaProperties = kafkaProperties;
    }

    @Override
    public void publish(LoginTrackingResult result) {
        var message = toMessage(result);

        // Topic name is externalized and can differ between environments.
        var topic = kafkaProperties.topics().producer().loginTrackingResult();

        // Keying by messageId keeps all duplicates for the same message on the same partition.
        var key = result.getMessageId().toString();

        log.info("Publishing login tracking result: topic={}, key={}, messageId={}, customerId={}, requestResult={}",
                topic, key, result.getMessageId(), result.getCustomerId(), result.getRequestResult());

        kafkaTemplate.send(topic, key, message);
    }

    private LoginTrackingResultMessage toMessage(LoginTrackingResult result) {
        return new LoginTrackingResultMessage(
                result.getMessageId(),
                result.getCustomerId(),
                result.getUsername(),
                result.getClient(),
                result.getTimestamp(),
                result.getCustomerIp(),
                result.getRequestResult()
        );
    }
}

