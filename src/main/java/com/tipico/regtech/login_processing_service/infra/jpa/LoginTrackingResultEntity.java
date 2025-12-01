package com.tipico.regtech.login_processing_service.infra.jpa;

import com.tipico.regtech.login_processing_service.domain.ClientType;
import com.tipico.regtech.login_processing_service.domain.RequestResult;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "login_tracking_result")
public class LoginTrackingResultEntity {

    @Id
    @Column(name = "message_id", nullable = false, updatable = false)
    private UUID messageId;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "username", nullable = false)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(name = "client", nullable = false)
    private ClientType client;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @Column(name = "customer_ip", nullable = false)
    private String customerIp;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_result", nullable = false)
    private RequestResult requestResult;

    protected LoginTrackingResultEntity() {
        // JPA requires a no-arg constructor
    }

    public LoginTrackingResultEntity(UUID messageId,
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

    public void setMessageId(UUID messageId) {
        this.messageId = messageId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setClient(ClientType client) {
        this.client = client;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public void setCustomerIp(String customerIp) {
        this.customerIp = customerIp;
    }

    public void setRequestResult(RequestResult requestResult) {
        this.requestResult = requestResult;
    }
}
