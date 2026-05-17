package com.betatrem.auth_application.query.check_permission;

import com.betatrem.auth_application.decision.AuthorizationDecisionService;
import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class CheckPermissionHandlerFactory {
    private CheckPermissionHandlerFactory() {}

    public static IQueryHandler<CheckPermissionQuery, Result<CheckPermissionResult>> create(
            AuthorizationProfileResolver profileResolver,
            AuthorizationDecisionService decisionService,
            IExecutionContext executionContext) {
        return new CheckPermissionQueryHandler(
                profileResolver,
                decisionService,
                executionContext,
                new CheckPermissionValidator());
    }
}
