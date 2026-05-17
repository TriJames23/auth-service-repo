package com.betatrem.auth_application.query.check_permission;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.decision.AuthorizationDecisionService;
import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionRequest;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;

class CheckPermissionQueryHandler implements IQueryHandler<CheckPermissionQuery, Result<CheckPermissionResult>> {

    private final AuthorizationProfileResolver profileResolver;
    private final AuthorizationDecisionService decisionService;
    private final IExecutionContext executionContext;
    private final CheckPermissionValidator validator;

    CheckPermissionQueryHandler(
            AuthorizationProfileResolver profileResolver,
            AuthorizationDecisionService decisionService,
            IExecutionContext executionContext,
            CheckPermissionValidator validator) {
        this.profileResolver = profileResolver;
        this.decisionService = decisionService;
        this.executionContext = executionContext;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<CheckPermissionResult>> handle(CheckPermissionQuery query) {
        var validation = validator.validate(new ValidationContext<>(query));
        if (!validation.isValid()) {
            return CompletableFuture.completedFuture(Result.failure(validation.getErrors().get(0).getMessage(), "VALIDATION_ERROR"));
        }

        String userId = executionContext.identity().userId().orElse(null);
        String tenantId = executionContext.identity().tenantId().orElse(null);
        if (userId == null || tenantId == null) {
            return CompletableFuture.completedFuture(Result.failure("Unauthenticated", "UNAUTHORIZED"));
        }

        var profile = profileResolver.resolve(userId, tenantId);
        var decision = decisionService.decide(profile, new DecidePermissionRequest(userId, tenantId, query.request().permissionCode().trim(), Map.of()));
        return CompletableFuture.completedFuture(Result.success(new CheckPermissionResult(decision.allowed())));
    }
}
