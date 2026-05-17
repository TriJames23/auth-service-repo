package com.betatrem.auth_application.command.initialize_user_permissions;

import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommand;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.security.IAuthorize;
import com.betatrem.shared_kernel_application.security.InternalOnly;

@IAuthorize(authenticated = false)
@InternalOnly
public record InitializeUserPermissionsCommand(InitializeUserPermissionsRequest request)
        implements ICommand<Result<InitializeUserPermissionsResult>> {
}
