package com.betatrem.auth_application.decision.decide_permission;

import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.decision.AuthorizationDecisionService;
import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;

class DecidePermissionQueryHandler implements IQueryHandler<DecidePermissionQuery, Result<DecidePermissionResult>> {

    private final AuthorizationProfileResolver profileResolver;
    private final AuthorizationDecisionService decisionService;
    private final IExecutionContext executionContext;
    private final DecidePermissionValidator validator;

    DecidePermissionQueryHandler(
            AuthorizationProfileResolver profileResolver,
            AuthorizationDecisionService decisionService,
            IExecutionContext executionContext,
            DecidePermissionValidator validator) {
        this.profileResolver = profileResolver;
        this.decisionService = decisionService;
        this.executionContext = executionContext;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<DecidePermissionResult>> handle(DecidePermissionQuery query) {
        var validation = validator.validate(new ValidationContext<>(query));
        if (!validation.isValid()) {
            return CompletableFuture.completedFuture(Result.failure(
                    validation.getErrors().get(0).getMessage(),
                    "VALIDATION_ERROR"));
        }

        String userId = query.request().userId() != null && !query.request().userId().isBlank()
                ? query.request().userId().trim()
                : executionContext.identity().userId().orElse(null);
        String tenantId = query.request().tenantId() != null && !query.request().tenantId().isBlank()
                ? query.request().tenantId().trim()
                : executionContext.identity().tenantId().orElse(null);
        if (userId == null || tenantId == null) {
            return CompletableFuture.completedFuture(Result.failure("Unauthenticated", "UNAUTHORIZED"));
        }

        var profile = profileResolver.resolve(userId, tenantId);
        return CompletableFuture.completedFuture(Result.success(decisionService.decide(
                profile,
                new DecidePermissionRequest(userId, tenantId, query.request().action(), query.request().resource()))));
    }
}
