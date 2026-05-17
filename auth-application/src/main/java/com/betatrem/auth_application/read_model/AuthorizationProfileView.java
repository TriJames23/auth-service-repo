package com.betatrem.auth_application.read_model;

import java.util.List;
import java.util.Map;
import java.io.Serializable;
import java.util.Locale;

import com.betatrem.auth_domain.model.enums.SystemRole;
import com.betatrem.shared_kernel_application.common.interfaces.read_model.IReadModel;

public record AuthorizationProfileView(
        String userId,
        String tenantId,
        List<SystemRole> roles,
        List<String> permissions,
        Map<String, String> claims,
        long version) implements IReadModel, Serializable {

    public static AuthorizationProfileView empty(String userId, String tenantId, long version) {
        return new AuthorizationProfileView(userId, tenantId, List.of(), List.of(), Map.of(), version);
    }

    public boolean hasPermission(String action) {
        if (action == null || action.isBlank() || permissions == null) {
            return false;
        }
        String normalized = action.trim().toLowerCase(Locale.ROOT);
        return permissions.stream()
                .filter(permission -> permission != null && !permission.isBlank())
                .map(permission -> permission.trim().toLowerCase(Locale.ROOT))
                .anyMatch(normalized::equals);
    }
}
