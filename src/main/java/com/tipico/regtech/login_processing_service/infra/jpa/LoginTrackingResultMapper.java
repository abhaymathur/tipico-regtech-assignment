package com.tipico.regtech.login_processing_service.infra.jpa;

import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;
import org.springframework.stereotype.Component;

@Component
public class LoginTrackingResultMapper {

    public LoginTrackingResultEntity toEntity(LoginTrackingResult domain) {
        if (domain == null) {
            return null;
        }

        return new LoginTrackingResultEntity(
                domain.getMessageId(),
                domain.getCustomerId(),
                domain.getUsername(),
                domain.getClient(),
                domain.getTimestamp(),
                domain.getCustomerIp(),
                domain.getRequestResult()
        );
    }

    public LoginTrackingResult toDomain(LoginTrackingResultEntity entity) {
        if (entity == null) {
            return null;
        }

        return new LoginTrackingResult(
                entity.getMessageId(),
                entity.getCustomerId(),
                entity.getUsername(),
                entity.getClient(),
                entity.getTimestamp(),
                entity.getCustomerIp(),
                entity.getRequestResult()
        );
    }
}
