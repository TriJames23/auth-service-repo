package com.betatrem.auth_application.command.assign_role_to_user;

import java.util.UUID;

import com.betatrem.auth_domain.model.enums.SystemRole;

public record AssignRoleToUserRequest(UUID userId, String tenantId, SystemRole role) {
}
