package com.tipico.regtech.login_processing_service.domain;

import java.time.Instant;
import java.util.UUID;

public final class CustomerLoginEvent {

    private final UUID messageId;
    private final UUID customerId;
    private final ClientType client;
    private final Instant timestamp;
    private final String customerIp;
    private final String username;

    public CustomerLoginEvent(UUID messageId, UUID customerId, String username, ClientType client, Instant timestamp, String customerIp) {
        this.messageId = messageId;
        this.customerId = customerId;
        this.client = client;
        this.timestamp = timestamp;
        this.customerIp = customerIp;
        this.username = username;
    }

    public UUID getMessageId() {
        return messageId;
    }

    public UUID getCustomerId() {
        return customerId;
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

    public String getUsername() {
        return username;
    }
}