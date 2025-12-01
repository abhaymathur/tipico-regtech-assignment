package com.tipico.regtech.login_processing_service.infra.rest;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Binds to app.tracking-service.* in application.yml
@ConfigurationProperties(prefix = "app.tracking-service")
public record TrackingServiceProperties(
        String baseUrl,                 //  https://customer-tracking-service
        String apiVersion,              //  v1
        String loginPath,               //  /api/trackLogin/{customerId}
        RetryProperties retry,
        String username,
        String password
) {
    public record RetryProperties(                   // nested retry config
            int maxRetries
    ) {

    }
}
