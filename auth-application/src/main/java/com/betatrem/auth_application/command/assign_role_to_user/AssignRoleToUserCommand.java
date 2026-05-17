package com.betatrem.auth_application.command.assign_role_to_user;

import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommand;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.security.IAuthorize;

@IAuthorize(authenticated = true, roles = { "ADMIN" }, policies = { "user:manage" })
public record AssignRoleToUserCommand(AssignRoleToUserRequest request) implements ICommand<Result<AssignRoleToUserResult>> {
}
