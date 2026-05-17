package com.betatrem.auth_infrastructure_persistence.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betatrem.auth_infrastructure_persistence.entities.RoleJpaEntity;

public interface RoleSpringDataRepository extends JpaRepository<RoleJpaEntity, UUID> {
    Optional<RoleJpaEntity> findByName(String name);
    boolean existsByName(String name);
}
