package com.betatrem.auth_application.command.assign_role_to_user;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class AssignRoleToUserHandlerFactory {
    private AssignRoleToUserHandlerFactory() {}

    public static ICommandHandler<AssignRoleToUserCommand, Result<AssignRoleToUserResult>> create(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return new AssignRoleToUserCommandHandler(
                userRoleRepository,
                roleRepository,
                subjectVersionRepository,
                profileResolver,
                new AssignRoleToUserValidator());
    }
}
