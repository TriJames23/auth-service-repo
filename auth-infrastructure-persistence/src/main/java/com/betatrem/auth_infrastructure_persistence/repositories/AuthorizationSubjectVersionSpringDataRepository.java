package com.betatrem.auth_infrastructure_persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betatrem.auth_infrastructure_persistence.entities.AuthorizationSubjectVersionId;
import com.betatrem.auth_infrastructure_persistence.entities.AuthorizationSubjectVersionJpaEntity;

public interface AuthorizationSubjectVersionSpringDataRepository
        extends JpaRepository<AuthorizationSubjectVersionJpaEntity, AuthorizationSubjectVersionId> {
}
