package com.betatrem.auth_application.query.get_authorization_profile;

import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;

class GetAuthorizationProfileQueryHandler implements IQueryHandler<GetAuthorizationProfileQuery, Result<GetAuthorizationProfileResult>> {

    private final AuthorizationProfileResolver profileResolver;
    private final IExecutionContext executionContext;
    private final GetAuthorizationProfileValidator validator;

    GetAuthorizationProfileQueryHandler(
            AuthorizationProfileResolver profileResolver,
            IExecutionContext executionContext,
            GetAuthorizationProfileValidator validator) {
        this.profileResolver = profileResolver;
        this.executionContext = executionContext;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<GetAuthorizationProfileResult>> handle(GetAuthorizationProfileQuery query) {
        var validation = validator.validate(new ValidationContext<>(query));
        if (!validation.isValid()) {
            return CompletableFuture.completedFuture(Result.failure(validation.getErrors().get(0).getMessage(), "VALIDATION_ERROR"));
        }
        var request = query.request();
        String userId = request.userId() != null && !request.userId().isBlank()
                ? request.userId().trim()
                : executionContext.identity().userId().orElse(null);
        String tenantId = request.tenantId() != null && !request.tenantId().isBlank()
                ? request.tenantId().trim()
                : executionContext.identity().tenantId().orElse(null);
        if (userId == null || tenantId == null) {
            System.err.println("GetAuthorizationProfileQueryHandler failed: userId=" + userId + ", tenantId=" + tenantId);
            return CompletableFuture.completedFuture(Result.failure("Unauthenticated: userId or tenantId missing", "UNAUTHORIZED"));
        }

        var profile = profileResolver.resolve(userId, tenantId);
        return CompletableFuture.completedFuture(Result.success(new GetAuthorizationProfileResult(
                profile.userId(),
                profile.tenantId(),
                profile.roles(),
                profile.permissions(),
                profile.claims(),
                profile.version())));
    }
}
