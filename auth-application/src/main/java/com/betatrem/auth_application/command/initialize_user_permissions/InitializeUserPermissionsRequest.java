package com.betatrem.auth_application.command.initialize_user_permissions;

import java.util.UUID;

public record InitializeUserPermissionsRequest(UUID userId, String tenantId) {
}
