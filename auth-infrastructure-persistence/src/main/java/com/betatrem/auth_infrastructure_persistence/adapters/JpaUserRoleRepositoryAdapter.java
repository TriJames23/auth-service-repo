package com.betatrem.auth_infrastructure_persistence.adapters;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.auth_infrastructure_persistence.entities.UserRoleId;
import com.betatrem.auth_infrastructure_persistence.entities.UserRoleJpaEntity;
import com.betatrem.auth_infrastructure_persistence.repositories.UserRoleSpringDataRepository;

public class JpaUserRoleRepositoryAdapter implements IUserRoleRepository {

    private static final Logger log = LoggerFactory.getLogger(JpaUserRoleRepositoryAdapter.class);

    private final UserRoleSpringDataRepository repo;

    public JpaUserRoleRepositoryAdapter(UserRoleSpringDataRepository repo) {
        this.repo = repo;
    }

    @Override
    public void assignRole(UUID userId, String tenantId, RoleId roleId) {
        log.info("Assigning role: userId={}, tenantId={}, roleId={}", userId, tenantId, roleId);
        if (userId == null || roleId == null || tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("userId, tenantId, roleId are required");
        }

        UserRoleId id = new UserRoleId(tenantId.trim(), userId, roleId.getValue());
        if (repo.existsById(id)) {
            log.info("Role already assigned (idempotent skip): {}", id);
            return; // idempotent
        }

        log.info("Creating new UserRoleJpaEntity for id: {}", id);
        UserRoleJpaEntity entity = new UserRoleJpaEntity();
        entity.setId(id);
        System.out.println(">>> [DIAGNOSTIC] JpaUserRoleRepositoryAdapter: Saving UserRoleJpaEntity");
        repo.save(entity);
        System.out.println(">>> [DIAGNOSTIC] JpaUserRoleRepositoryAdapter: Save completed");
        log.info("UserRoleJpaEntity saved successfully");
    }
}
