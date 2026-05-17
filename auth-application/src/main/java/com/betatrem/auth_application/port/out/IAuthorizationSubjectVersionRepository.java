package com.betatrem.auth_application.port.out;

public interface IAuthorizationSubjectVersionRepository {
    long getCurrentVersion(String userId, String tenantId);

    long bumpVersion(String userId, String tenantId);
}
