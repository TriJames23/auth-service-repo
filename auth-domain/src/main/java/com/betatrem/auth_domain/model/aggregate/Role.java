package com.betatrem.auth_domain.model.aggregate;

import java.util.HashSet;
import java.util.Set;

import com.betatrem.auth_domain.model.value_object.PermissionId;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.auth_domain.model.value_object.RoleName;
import com.betatrem.shared_kernel_domain.common.AggregateRootBase;
import com.betatrem.shared_kernel_domain.common.DomainEventBase;

public final class Role extends AggregateRootBase<RoleId> {
    private final Set<PermissionId> permissions = new HashSet<>();
    private final RoleName name;
    private final String description;
    private final boolean isSystem;

    public Role(RoleId id, RoleName name, String description, boolean isSystem) {
        super(id);
        if (name == null) {
            throw new IllegalArgumentException("Role name is required");
        }
        this.name = name;
        this.description = description;
        this.isSystem = isSystem;
    }

    public static Role reconstitute(
            RoleId id,
            RoleName name,
            String description,
            boolean isSystem,
            Set<PermissionId> permissions,
            long version,
            boolean deleted) {
        Role role = new Role(id, name, description, isSystem);
        if (permissions != null) {
            role.permissions.addAll(permissions);
        }
        role.setVersionForReconstitution(version);
        role.setDeletedForReconstitution(deleted);
        return role;
    }

    public RoleName getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSystem() {
        return isSystem;
    }

    public Set<PermissionId> getPermissions() {
        return Set.copyOf(permissions);
    }

    public void addPermission(PermissionId permissionId) {
        permissions.add(permissionId);
    }

    @Override
    protected void when(DomainEventBase<RoleId> event) {
        // placeholder for event sourcing
    }
}
