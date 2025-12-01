package com.tipico.regtech.login_processing_service.infra.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LoginTrackingResultJpaRepository extends JpaRepository<LoginTrackingResultEntity, UUID> {
    // basic CRUD
}
