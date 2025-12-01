package com.tipico.regtech.login_processing_service.application;

import com.tipico.regtech.login_processing_service.domain.CustomerLoginEvent;
import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;

public interface LoginProcessor {
    LoginTrackingResult process(CustomerLoginEvent event);
}
