package com.betatrem.auth_application.decision.decide_permission;

import java.util.Map;

public record DecidePermissionRequest(
        String userId,
        String tenantId,
        String action,
        Map<String, Object> resource) {
}
