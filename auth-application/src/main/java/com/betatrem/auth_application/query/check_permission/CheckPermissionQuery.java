package com.betatrem.auth_application.query.check_permission;

import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQuery;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.security.IAuthorize;

@IAuthorize(authenticated = true)
public record CheckPermissionQuery(CheckPermissionRequest request) implements IQuery<Result<CheckPermissionResult>> {
}
