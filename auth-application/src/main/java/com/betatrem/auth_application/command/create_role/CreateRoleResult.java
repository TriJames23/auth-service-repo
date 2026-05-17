package com.betatrem.auth_application.command.create_role;

import java.util.UUID;

public record CreateRoleResult(UUID roleId, String name) {
}

