package com.betatrem.auth_infrastructure_persistence.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betatrem.auth_infrastructure_persistence.entities.PermissionJpaEntity;

public interface PermissionSpringDataRepository extends JpaRepository<PermissionJpaEntity, UUID> {
    Optional<PermissionJpaEntity> findByCode(String code);
}

