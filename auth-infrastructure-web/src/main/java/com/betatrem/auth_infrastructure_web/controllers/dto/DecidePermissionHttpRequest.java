package com.betatrem.auth_infrastructure_web.controllers.dto;

import java.util.Map;

public record DecidePermissionHttpRequest(
        String userId,
        String tenantId,
        String action,
        Map<String, Object> resource) {
}
