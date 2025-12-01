package com.tipico.regtech.login_processing_service.port;

import java.util.UUID;

public interface TrackingClient {
    /**
     * Calls customer-tracking-service for the given customer.
     *
     * @return true if tracking succeeded (HTTP 200), false otherwise.
     */
    boolean trackCustomerLogin(UUID customerId);
}
