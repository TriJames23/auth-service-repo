package com.betatrem.auth_infrastructure_persistence.adapters;

import java.util.Optional;
import java.util.UUID;

import com.betatrem.auth_application.port.out.IPermissionRepository;
import com.betatrem.auth_domain.model.value_object.PermissionCode;
import com.betatrem.auth_domain.model.value_object.PermissionId;
import com.betatrem.auth_infrastructure_persistence.entities.PermissionJpaEntity;
import com.betatrem.auth_infrastructure_persistence.repositories.PermissionSpringDataRepository;

public class JpaPermissionRepositoryAdapter implements IPermissionRepository {

    private final PermissionSpringDataRepository repo;

    public JpaPermissionRepositoryAdapter(PermissionSpringDataRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<PermissionId> findIdByCode(PermissionCode code) {
        if (code == null) return Optional.empty();
        return repo.findByCode(code.getValue()).map(p -> new PermissionId(p.getId()));
    }

    @Override
    public PermissionId getOrCreate(PermissionCode code) {
        if (code == null) {
            throw new IllegalArgumentException("permission code is required");
        }

        String normalized = code.getValue();
        return repo.findByCode(normalized)
                .map(p -> new PermissionId(p.getId()))
                .orElseGet(() -> {
                    PermissionJpaEntity entity = new PermissionJpaEntity();
                    entity.setIdValue(UUID.randomUUID());
                    entity.setCode(normalized);
                    repo.save(entity);
                    return new PermissionId(entity.getId());
                });
    }
}
