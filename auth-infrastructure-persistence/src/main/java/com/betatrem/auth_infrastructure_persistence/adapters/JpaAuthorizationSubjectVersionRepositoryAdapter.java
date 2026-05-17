package com.betatrem.auth_infrastructure_persistence.adapters;

import java.time.Instant;
import java.util.UUID;

import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_infrastructure_persistence.entities.AuthorizationSubjectVersionId;
import com.betatrem.auth_infrastructure_persistence.entities.AuthorizationSubjectVersionJpaEntity;
import com.betatrem.auth_infrastructure_persistence.repositories.AuthorizationSubjectVersionSpringDataRepository;

public final class JpaAuthorizationSubjectVersionRepositoryAdapter implements IAuthorizationSubjectVersionRepository {

    private final AuthorizationSubjectVersionSpringDataRepository repository;

    public JpaAuthorizationSubjectVersionRepositoryAdapter(AuthorizationSubjectVersionSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public long getCurrentVersion(String userId, String tenantId) {
        if (userId == null || userId.isBlank() || tenantId == null || tenantId.isBlank()) {
            return 0L;
        }
        return repository.findById(new AuthorizationSubjectVersionId(UUID.fromString(userId), tenantId.trim()))
                .map(AuthorizationSubjectVersionJpaEntity::getVersion)
                .orElse(0L);
    }

    @Override
    public long bumpVersion(String userId, String tenantId) {
        if (userId == null || userId.isBlank() || tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("userId and tenantId are required");
        }

        AuthorizationSubjectVersionId id = new AuthorizationSubjectVersionId(UUID.fromString(userId), tenantId.trim());
        AuthorizationSubjectVersionJpaEntity entity = repository.findById(id).orElseGet(() -> {
            AuthorizationSubjectVersionJpaEntity created = new AuthorizationSubjectVersionJpaEntity();
            created.setId(id);
            created.setVersion(0L);
            return created;
        });

        long nextVersion = entity.getVersion() + 1;
        entity.setVersion(nextVersion);
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
        return nextVersion;
    }
}
