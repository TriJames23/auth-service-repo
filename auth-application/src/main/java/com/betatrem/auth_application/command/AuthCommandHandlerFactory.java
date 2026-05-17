package com.betatrem.auth_application.command;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserCommand;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserHandlerFactory;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserResult;
import com.betatrem.auth_application.command.create_role.CreateRoleCommand;
import com.betatrem.auth_application.command.create_role.CreateRoleHandlerFactory;
import com.betatrem.auth_application.command.create_role.CreateRoleResult;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleCommand;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleHandlerFactory;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleResult;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsCommand;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsHandlerFactory;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsResult;
import com.betatrem.auth_application.port.out.IAuthorizationReadRepository;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IPermissionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class AuthCommandHandlerFactory {
    private AuthCommandHandlerFactory() {
    }

    public static final class RoleCommands {
        private RoleCommands() {
        }

        public static ICommandHandler<CreateRoleCommand, Result<CreateRoleResult>> createRole(IRoleRepository roleRepository) {
            return CreateRoleHandlerFactory.create(roleRepository);
        }

        public static ICommandHandler<GrantPermissionToRoleCommand, Result<GrantPermissionToRoleResult>> grantPermissionToRole(
                IRoleRepository roleRepository,
                IPermissionRepository permissionRepository,
                IAuthorizationReadRepository authorizationReadRepository,
                IAuthorizationSubjectVersionRepository subjectVersionRepository,
                AuthorizationProfileResolver profileResolver) {
            return GrantPermissionToRoleHandlerFactory.create(
                    roleRepository,
                    permissionRepository,
                    authorizationReadRepository,
                    subjectVersionRepository,
                    profileResolver);
        }
    }

    public static final class UserRoleCommands {
        private UserRoleCommands() {
        }

        public static ICommandHandler<AssignRoleToUserCommand, Result<AssignRoleToUserResult>> assignRoleToUser(
                IUserRoleRepository userRoleRepository,
                IRoleRepository roleRepository,
                IAuthorizationSubjectVersionRepository subjectVersionRepository,
                AuthorizationProfileResolver profileResolver) {
            return AssignRoleToUserHandlerFactory.create(
                    userRoleRepository,
                    roleRepository,
                    subjectVersionRepository,
                    profileResolver);
        }

        public static ICommandHandler<InitializeUserPermissionsCommand, Result<InitializeUserPermissionsResult>> initializeUserPermissions(
                IUserRoleRepository userRoleRepository,
                IRoleRepository roleRepository,
                IAuthorizationSubjectVersionRepository subjectVersionRepository,
                AuthorizationProfileResolver profileResolver) {
            return InitializeUserPermissionsHandlerFactory.create(
                    userRoleRepository,
                    roleRepository,
                    subjectVersionRepository,
                    profileResolver);
        }
    }
}
