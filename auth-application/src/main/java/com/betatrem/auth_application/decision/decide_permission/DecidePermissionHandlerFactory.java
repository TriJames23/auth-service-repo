package com.betatrem.auth_application.decision.decide_permission;

import com.betatrem.auth_application.decision.AuthorizationDecisionService;
import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class DecidePermissionHandlerFactory {
    private DecidePermissionHandlerFactory() {
    }

    public static IQueryHandler<DecidePermissionQuery, Result<DecidePermissionResult>> create(
            AuthorizationProfileResolver profileResolver,
            AuthorizationDecisionService decisionService,
            IExecutionContext executionContext) {
        return new DecidePermissionQueryHandler(
                profileResolver,
                decisionService,
                executionContext,
                new DecidePermissionValidator());
    }
}
