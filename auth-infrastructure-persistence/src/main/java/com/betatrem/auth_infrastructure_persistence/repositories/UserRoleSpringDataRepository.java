package com.betatrem.auth_infrastructure_persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betatrem.auth_infrastructure_persistence.entities.UserRoleId;
import com.betatrem.auth_infrastructure_persistence.entities.UserRoleJpaEntity;

public interface UserRoleSpringDataRepository extends JpaRepository<UserRoleJpaEntity, UserRoleId> {
}

