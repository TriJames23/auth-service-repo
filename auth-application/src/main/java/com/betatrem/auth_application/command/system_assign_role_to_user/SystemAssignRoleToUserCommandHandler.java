package com.betatrem.auth_application.command.system_assign_role_to_user;

import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.auth_domain.model.aggregate.Role;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;

class SystemAssignRoleToUserCommandHandler
        implements ICommandHandler<SystemAssignRoleToUserCommand, Result<SystemAssignRoleToUserResult>> {

    private final IUserRoleRepository userRoleRepository;
    private final IRoleRepository roleRepository;
    private final IAuthorizationSubjectVersionRepository subjectVersionRepository;
    private final AuthorizationProfileResolver profileResolver;
    private final SystemAssignRoleToUserValidator validator;

    SystemAssignRoleToUserCommandHandler(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver,
            SystemAssignRoleToUserValidator validator) {
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
        this.subjectVersionRepository = subjectVersionRepository;
        this.profileResolver = profileResolver;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<SystemAssignRoleToUserResult>> handle(SystemAssignRoleToUserCommand command) {
        var validation = validator.validate(new ValidationContext<>(command));
        if (!validation.isValid()) {
            return CompletableFuture.completedFuture(Result.failure(
                    validation.getErrors().get(0).getMessage(),
                    "VALIDATION_ERROR"));
        }

        var request = command.request();
        Role persistedRole = roleRepository.findBySystemRole(request.role()).orElse(null);
        if (persistedRole == null) {
            return CompletableFuture.completedFuture(Result.failure("Role not found", "NOT_FOUND"));
        }

        userRoleRepository.assignRole(request.userId(), request.tenantId(), persistedRole.getId());
        subjectVersionRepository.bumpVersion(request.userId().toString(), request.tenantId());
        profileResolver.evict(request.userId().toString(), request.tenantId());

        return CompletableFuture.completedFuture(Result.success(new SystemAssignRoleToUserResult(
                request.userId(),
                request.tenantId(),
                request.role())));
    }
}
