package com.betatrem.auth_application.port.out;

import java.util.UUID;

import com.betatrem.auth_domain.model.value_object.RoleId;

/**
 * Service-specific support port for role assignment persistence.
 *
 * <p>This remains outside the kernel repository semantic bases because it models a relationship
 * write operation, not aggregate lifecycle or read-model lookup.
 */
public interface IUserRoleRepository {
    void assignRole(UUID userId, String tenantId, RoleId roleId);
}
