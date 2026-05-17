package com.betatrem.auth_application.query.get_authorization_profile;

public record AuthorizationSubjectId(
        String userId,
        String tenantId) {
}
