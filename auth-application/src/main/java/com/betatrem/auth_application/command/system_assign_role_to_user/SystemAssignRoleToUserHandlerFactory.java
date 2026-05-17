package com.betatrem.auth_application.command.system_assign_role_to_user;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class SystemAssignRoleToUserHandlerFactory {
    private SystemAssignRoleToUserHandlerFactory() {
    }

    public static ICommandHandler<SystemAssignRoleToUserCommand, Result<SystemAssignRoleToUserResult>> create(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return new SystemAssignRoleToUserCommandHandler(
                userRoleRepository,
                roleRepository,
                subjectVersionRepository,
                profileResolver,
                new SystemAssignRoleToUserValidator());
    }
}
