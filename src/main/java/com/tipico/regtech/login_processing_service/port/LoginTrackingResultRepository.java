package com.tipico.regtech.login_processing_service.port;

import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;

import java.util.Optional;
import java.util.UUID;

public interface LoginTrackingResultRepository {

    Optional<LoginTrackingResult> findByMessageId(UUID messageId);

    LoginTrackingResult save(LoginTrackingResult result);
}
