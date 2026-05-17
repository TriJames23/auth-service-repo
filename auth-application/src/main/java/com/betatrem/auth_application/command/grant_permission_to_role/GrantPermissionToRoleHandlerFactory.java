package com.betatrem.auth_application.command.grant_permission_to_role;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationReadRepository;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IPermissionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class GrantPermissionToRoleHandlerFactory {
    private GrantPermissionToRoleHandlerFactory() {}

    public static ICommandHandler<GrantPermissionToRoleCommand, Result<GrantPermissionToRoleResult>> create(
            IRoleRepository roleRepository,
            IPermissionRepository permissionRepository,
            IAuthorizationReadRepository authorizationReadRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return new GrantPermissionToRoleCommandHandler(
                roleRepository,
                permissionRepository,
                authorizationReadRepository,
                subjectVersionRepository,
                profileResolver,
                new GrantPermissionToRoleValidator());
    }
}
