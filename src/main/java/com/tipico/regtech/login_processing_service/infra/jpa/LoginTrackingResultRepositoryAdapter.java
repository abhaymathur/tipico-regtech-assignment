package com.tipico.regtech.login_processing_service.infra.jpa;

import com.tipico.regtech.login_processing_service.domain.LoginTrackingResult;
import com.tipico.regtech.login_processing_service.port.LoginTrackingResultRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class LoginTrackingResultRepositoryAdapter implements LoginTrackingResultRepository {

    private final LoginTrackingResultJpaRepository jpaRepository;
    private final LoginTrackingResultMapper mapper;

    public LoginTrackingResultRepositoryAdapter(LoginTrackingResultJpaRepository jpaRepository,
                                                LoginTrackingResultMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<LoginTrackingResult> findByMessageId(UUID messageId) {
        return jpaRepository.findById(messageId)
                .map(mapper::toDomain);
    }

    @Override
    public LoginTrackingResult save(LoginTrackingResult result) {
        LoginTrackingResultEntity entity = mapper.toEntity(result);
        LoginTrackingResultEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
