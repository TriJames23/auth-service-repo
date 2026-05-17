package com.betatrem.auth_application.command.initialize_user_permissions;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class InitializeUserPermissionsHandlerFactory {
    private InitializeUserPermissionsHandlerFactory() {
    }

    public static ICommandHandler<InitializeUserPermissionsCommand, Result<InitializeUserPermissionsResult>> create(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return new InitializeUserPermissionsCommandHandler(
                userRoleRepository,
                roleRepository,
                subjectVersionRepository,
                profileResolver,
                new InitializeUserPermissionsValidator());
    }
}
