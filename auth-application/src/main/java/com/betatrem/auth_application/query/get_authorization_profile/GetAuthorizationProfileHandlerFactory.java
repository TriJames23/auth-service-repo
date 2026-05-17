package com.betatrem.auth_application.query.get_authorization_profile;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class GetAuthorizationProfileHandlerFactory {
    private GetAuthorizationProfileHandlerFactory() {}

    public static IQueryHandler<GetAuthorizationProfileQuery, Result<GetAuthorizationProfileResult>> create(
            AuthorizationProfileResolver profileResolver,
            IExecutionContext executionContext) {
        return new GetAuthorizationProfileQueryHandler(
                profileResolver,
                executionContext,
                new GetAuthorizationProfileValidator());
    }
}
