package com.betatrem.auth_application.query;

import com.betatrem.auth_application.decision.AuthorizationDecisionService;
import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionHandlerFactory;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionQuery;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionResult;
import com.betatrem.auth_application.query.check_permission.CheckPermissionHandlerFactory;
import com.betatrem.auth_application.query.check_permission.CheckPermissionQuery;
import com.betatrem.auth_application.query.check_permission.CheckPermissionResult;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileHandlerFactory;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileQuery;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileResult;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class AuthQueryHandlerFactory {
    private AuthQueryHandlerFactory() {
    }

    public static final class PermissionQueries {
        private PermissionQueries() {
        }

        public static IQueryHandler<CheckPermissionQuery, Result<CheckPermissionResult>> checkPermission(
                AuthorizationProfileResolver profileResolver,
                AuthorizationDecisionService decisionService,
                IExecutionContext executionContext) {
            return CheckPermissionHandlerFactory.create(profileResolver, decisionService, executionContext);
        }

        public static IQueryHandler<DecidePermissionQuery, Result<DecidePermissionResult>> decidePermission(
                AuthorizationProfileResolver profileResolver,
                AuthorizationDecisionService decisionService,
                IExecutionContext executionContext) {
            return DecidePermissionHandlerFactory.create(profileResolver, decisionService, executionContext);
        }
    }

    public static final class AuthorizationProfileQueries {
        private AuthorizationProfileQueries() {
        }

        public static IQueryHandler<GetAuthorizationProfileQuery, Result<GetAuthorizationProfileResult>> getAuthorizationProfile(
                AuthorizationProfileResolver profileResolver,
                IExecutionContext executionContext) {
            return GetAuthorizationProfileHandlerFactory.create(profileResolver, executionContext);
        }
    }
}
