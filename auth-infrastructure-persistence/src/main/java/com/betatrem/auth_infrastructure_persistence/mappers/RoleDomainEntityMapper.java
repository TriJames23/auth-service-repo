package com.betatrem.auth_infrastructure_persistence.mappers;

import java.util.HashSet;

import com.betatrem.auth_domain.model.aggregate.Role;
import com.betatrem.auth_domain.model.value_object.PermissionId;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.auth_domain.model.value_object.RoleName;
import com.betatrem.auth_infrastructure_persistence.entities.RoleJpaEntity;
import com.betatrem.shared_services_infrastructure_jpa.persistence.mapper.IDomainEntityMapper;

public final class RoleDomainEntityMapper implements IDomainEntityMapper<Role, RoleJpaEntity> {

    @Override
    public Role toDomain(RoleJpaEntity entity) {
        var permissions = new HashSet<PermissionId>();
        if (entity.getPermissions() != null) {
            entity.getPermissions().forEach(permission -> permissions.add(new PermissionId(permission.getId())));
        }
        return Role.reconstitute(
                new RoleId(entity.getId()),
                new RoleName(entity.getName()),
                entity.getDescription(),
                entity.isSystem(),
                permissions,
                entity.getVersion() != null ? entity.getVersion() : 0L,
                entity.isDeleted());
    }

    @Override
    public RoleJpaEntity toEntity(Role domain) {
        RoleJpaEntity entity = new RoleJpaEntity();
        entity.setIdValue(domain.getId().getValue());
        entity.setName(domain.getName().getValue());
        entity.setDescription(domain.getDescription());
        entity.setSystem(domain.isSystem());
        entity.setDeleted(domain.isDeleted());
        entity.setVersion(domain.getVersion());
        return entity;
    }
}
