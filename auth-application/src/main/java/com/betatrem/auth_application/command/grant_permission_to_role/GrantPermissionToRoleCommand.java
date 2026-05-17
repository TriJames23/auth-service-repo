package com.betatrem.auth_application.command.grant_permission_to_role;

import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommand;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.security.IAuthorize;

@IAuthorize(authenticated = true, roles = { "ADMIN" }, policies = { "user:manage" })
public record GrantPermissionToRoleCommand(GrantPermissionToRoleRequest request)
        implements ICommand<Result<GrantPermissionToRoleResult>> {
}
