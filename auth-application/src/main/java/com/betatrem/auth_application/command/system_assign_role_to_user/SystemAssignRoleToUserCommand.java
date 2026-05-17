package com.betatrem.auth_application.command.system_assign_role_to_user;

import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommand;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.security.InternalOnly;

@InternalOnly
public record SystemAssignRoleToUserCommand(SystemAssignRoleToUserRequest request)
        implements ICommand<Result<SystemAssignRoleToUserResult>> {
}
