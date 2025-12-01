package com.tipico.regtech.login_processing_service.port;

import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;

public interface LoginTrackingResultPublisher {
    void publish(LoginTrackingResult result);
}




