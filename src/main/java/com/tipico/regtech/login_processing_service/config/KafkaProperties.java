package com.tipico.regtech.login_processing_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Application-level Kafka configuration.
 * This is separate from Spring Boot's `spring.kafka.*` (producer/consumer settings).
 * Binds to:
 * app.kafka.topics.producer.login-tracking-result
 * app.kafka.topics.consumer.customer-login
 */
@ConfigurationProperties(prefix = "app.kafka")
public record KafkaProperties(
        Topics topics
) {

    public record Topics(
            Producer producer,
            Consumer consumer
    ) {
        public record Producer(
                String loginTrackingResult
        ) {}

        public record Consumer(
                String customerLogin
        ) {}
    }
}
