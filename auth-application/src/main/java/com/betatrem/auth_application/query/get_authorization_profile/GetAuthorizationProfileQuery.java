package com.betatrem.auth_application.query.get_authorization_profile;

import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQuery;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.security.IAuthorize;

@IAuthorize(authenticated = false)
public record GetAuthorizationProfileQuery(
        GetAuthorizationProfileRequest request) implements IQuery<Result<GetAuthorizationProfileResult>> {
}
