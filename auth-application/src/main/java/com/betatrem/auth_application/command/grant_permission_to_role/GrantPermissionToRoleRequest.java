package com.betatrem.auth_application.command.grant_permission_to_role;

import java.util.UUID;

public record GrantPermissionToRoleRequest(UUID roleId, String permissionCode) {
}

