package com.betatrem.auth_application.decision.decide_permission;

import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQuery;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.security.IAuthorize;

@IAuthorize(authenticated = true)
public record DecidePermissionQuery(
        DecidePermissionRequest request) implements IQuery<Result<DecidePermissionResult>> {
}
