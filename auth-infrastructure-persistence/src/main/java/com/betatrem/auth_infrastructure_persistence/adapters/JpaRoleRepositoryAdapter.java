package com.betatrem.auth_infrastructure_persistence.adapters;

import java.util.HashSet;
import java.util.Optional;

import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_domain.model.aggregate.Role;
import com.betatrem.auth_domain.model.enums.SystemRole;
import com.betatrem.auth_domain.model.value_object.PermissionId;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.auth_domain.model.value_object.RoleName;
import com.betatrem.auth_infrastructure_persistence.entities.PermissionJpaEntity;
import com.betatrem.auth_infrastructure_persistence.entities.RoleJpaEntity;
import com.betatrem.auth_infrastructure_persistence.mappers.RoleDomainEntityMapper;
import com.betatrem.auth_infrastructure_persistence.repositories.PermissionSpringDataRepository;
import com.betatrem.auth_infrastructure_persistence.repositories.RoleSpringDataRepository;
import com.betatrem.shared_services_infrastructure_jpa.persistence.repositories.JpaAggregateRepository;

/**
 * Command-side Role repository adapter.
 */
public final class JpaRoleRepositoryAdapter
        extends JpaAggregateRepository<Role, RoleJpaEntity, RoleId, java.util.UUID>
        implements IRoleRepository {

    private final RoleSpringDataRepository roleRepo;
    private final PermissionSpringDataRepository permissionRepo;

    public JpaRoleRepositoryAdapter(RoleSpringDataRepository roleRepo, PermissionSpringDataRepository permissionRepo) {
        super(roleRepo, new RoleDomainEntityMapper(), RoleId::getValue);
        this.roleRepo = roleRepo;
        this.permissionRepo = permissionRepo;
    }

    @Override
    public Optional<Role> findById(RoleId id) {
        return super.findById(id);
    }

    @Override
    public Optional<Role> findByName(RoleName name) {
        if (name == null) {
            return Optional.empty();
        }
        return roleRepo.findByName(name.getValue()).map(mapper::toDomain);
    }

    @Override
    public Optional<Role> findBySystemRole(SystemRole role) {
        if (role == null) {
            return Optional.empty();
        }
        return findByName(role.toRoleName());
    }

    @Override
    public boolean existsByName(RoleName name) {
        return name != null && roleRepo.existsByName(name.getValue());
    }

    @Override
    public void save(Role role) {
        if (role == null) {
            return;
        }

        var roleId = role.getId().getValue();
        RoleJpaEntity entity = roleRepo.findById(roleId).orElseGet(() -> mapper.toEntity(role));

        entity.setName(role.getName().getValue());
        entity.setDeleted(role.isDeleted());
        entity.setVersion(role.getVersion());

        if (entity.getPermissions() == null) {
            entity.setPermissions(new HashSet<>());
        } else {
            entity.getPermissions().clear();
        }
        for (PermissionId pid : role.getPermissions()) {
            PermissionJpaEntity p = permissionRepo.findById(pid.getValue())
                    .orElseThrow(() -> new IllegalStateException("Permission not found: " + pid.getValue()));
            entity.getPermissions().add(p);
        }

        roleRepo.save(entity);
    }
}
