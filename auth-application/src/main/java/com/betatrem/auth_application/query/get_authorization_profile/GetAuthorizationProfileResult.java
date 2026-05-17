package com.betatrem.auth_application.query.get_authorization_profile;

import java.util.List;
import java.util.Map;

import com.betatrem.auth_domain.model.enums.SystemRole;
import com.betatrem.shared_kernel_application.common.interfaces.read_model.IReadModel;

public record GetAuthorizationProfileResult(
        String userId,
        String tenantId,
        List<SystemRole> roles,
        List<String> permissions,
        Map<String, String> claims,
        long version) implements IReadModel {
}
