package com.betatrem.auth_application.command.initialize_user_permissions;

import java.util.UUID;

import com.betatrem.auth_domain.model.enums.SystemRole;

public record InitializeUserPermissionsResult(UUID userId, String tenantId, SystemRole role) {
}
