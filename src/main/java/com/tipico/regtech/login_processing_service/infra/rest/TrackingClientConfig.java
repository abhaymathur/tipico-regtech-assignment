package com.tipico.regtech.login_processing_service.infra.rest;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(TrackingServiceProperties.class)
public class TrackingClientConfig {

    @Bean
    public WebClient trackingWebClient(WebClient.Builder builder,
                                       TrackingServiceProperties properties) {

        var httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(3));

        return builder
                .baseUrl(properties.baseUrl().toString())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeaders(headers ->
                        headers.setBasicAuth(properties.username(), properties.password()))
                .build();
    }
}
