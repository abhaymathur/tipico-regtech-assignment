package com.tipico.regtech.login_processing_service.infra.kafka.producer;

import com.tipico.regtech.login_processing_service.domain.ClientType;
import com.tipico.regtech.login_processing_service.domain.RequestResult;

import java.time.Instant;
import java.util.UUID;

/**
 * Message sent to the "login-tracking-result" topic.
 * Modeled as a record because it's a pure data carrier.
 */
public record LoginTrackingResultMessage(
        UUID messageId,
        UUID customerId,
        String username,
        ClientType client,
        Instant timestamp,
        String customerIp,
        RequestResult requestResult
) {
}

