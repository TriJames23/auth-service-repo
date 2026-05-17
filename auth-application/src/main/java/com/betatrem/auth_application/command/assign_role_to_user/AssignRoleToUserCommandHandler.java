package com.betatrem.auth_application.command.assign_role_to_user;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_domain.model.aggregate.Role;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;

class AssignRoleToUserCommandHandler implements ICommandHandler<AssignRoleToUserCommand, Result<AssignRoleToUserResult>> {

    private final IUserRoleRepository userRoleRepository;
    private final IRoleRepository roleRepository;
    private final IAuthorizationSubjectVersionRepository subjectVersionRepository;
    private final AuthorizationProfileResolver profileResolver;
    private final AssignRoleToUserValidator validator;

    AssignRoleToUserCommandHandler(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver,
            AssignRoleToUserValidator validator) {
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
        this.subjectVersionRepository = subjectVersionRepository;
        this.profileResolver = profileResolver;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<AssignRoleToUserResult>> handle(AssignRoleToUserCommand command) {
        var validationResult = validator.validate(new ValidationContext<>(command));
        if (!validationResult.isValid()) {
            return CompletableFuture.completedFuture(Result.failure(validationResult.getErrors().get(0).getMessage(), "VALIDATION_ERROR"));
        }

        UUID userId = command.request().userId();
        String tenantId = command.request().tenantId();
        var role = command.request().role();

        Role persistedRole = roleRepository.findBySystemRole(role).orElse(null);
        if (persistedRole == null) {
            return CompletableFuture.completedFuture(Result.failure("Role not found", "NOT_FOUND"));
        }
        userRoleRepository.assignRole(userId, tenantId, persistedRole.getId());
        subjectVersionRepository.bumpVersion(userId.toString(), tenantId);
        profileResolver.evict(userId.toString(), tenantId);

        return CompletableFuture.completedFuture(Result.success(new AssignRoleToUserResult(userId, tenantId, role)));
    }
}
