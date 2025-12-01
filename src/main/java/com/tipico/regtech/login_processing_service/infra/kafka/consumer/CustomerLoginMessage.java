package com.tipico.regtech.login_processing_service.infra.kafka.consumer;

import com.tipico.regtech.login_processing_service.domain.ClientType;

import java.time.Instant;
import java.util.UUID;

/**
 * Kafka message payload for the "customer-login" input topic.
 * This is the shape of the JSON coming from Kafka.
 *  - customerId (uuid)
 *  - username
 *  - client (web/android/ios)
 *  - timestamp
 *  - messageId (uuid)
 *  - customerIp
 */
public record CustomerLoginMessage(
        UUID messageId,
        UUID customerId,
        String username,
        ClientType client,
        Instant timestamp,
        String customerIp
) {
}
