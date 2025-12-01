package com.tipico.regtech.login_processing_service.domain;

import java.time.Instant;
import java.util.UUID;

public final class LoginTrackingResult {

    private final UUID messageId;
    private final UUID customerId;
    private final String username;
    private final ClientType client;
    private final Instant timestamp;
    private final String customerIp;
    private final RequestResult requestResult;

    public LoginTrackingResult(UUID messageId,
                               UUID customerId,
                               String username,
                               ClientType client,
                               Instant timestamp,
                               String customerIp,
                               RequestResult requestResult) {
        this.messageId = messageId;
        this.customerId = customerId;
        this.username = username;
        this.client = client;
        this.timestamp = timestamp;
        this.customerIp = customerIp;
        this.requestResult = requestResult;
    }

    public UUID getMessageId() {
        return messageId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getUsername() {
        return username;
    }

    public ClientType getClient() {
        return client;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getCustomerIp() {
        return customerIp;
    }

    public RequestResult getRequestResult() {
        return requestResult;
    }

}