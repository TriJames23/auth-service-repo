package com.betatrem.auth_infrastructure_web.controllers.dto;

import java.util.UUID;

import com.betatrem.auth_domain.model.enums.SystemRole;

public record AssignRoleToUserHttpRequest(
        UUID userId,
        String tenantId,
        SystemRole role) {
}
