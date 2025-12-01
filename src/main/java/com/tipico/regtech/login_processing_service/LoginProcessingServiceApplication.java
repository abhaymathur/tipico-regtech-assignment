package com.tipico.regtech.login_processing_service;

import com.tipico.regtech.login_processing_service.config.KafkaProperties;
import com.tipico.regtech.login_processing_service.infra.rest.TrackingServiceProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
		KafkaProperties.class,
		TrackingServiceProperties.class
})
public class LoginProcessingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoginProcessingServiceApplication.class, args);
	}

}
