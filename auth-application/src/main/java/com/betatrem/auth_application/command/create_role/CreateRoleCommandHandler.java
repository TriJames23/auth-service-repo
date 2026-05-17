package com.betatrem.auth_application.command.create_role;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_domain.model.aggregate.Role;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.auth_domain.model.value_object.RoleName;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;

class CreateRoleCommandHandler implements ICommandHandler<CreateRoleCommand, Result<CreateRoleResult>> {

    private final IRoleRepository roleRepository;
    private final CreateRoleValidator validator;

    CreateRoleCommandHandler(IRoleRepository roleRepository, CreateRoleValidator validator) {
        this.roleRepository = roleRepository;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<CreateRoleResult>> handle(CreateRoleCommand command) {
        var validation = validator.validate(new ValidationContext<>(command));
        if (!validation.isValid()) {
            // Convert validation failures into Result errors (ADR-013 mapping rule).
            Result<CreateRoleResult> failed = Result.failure("Validation failed", "VALIDATION_ERROR");
            validation.getErrors().forEach(err -> failed.addError(err.getMessage(), "VALIDATION_ERROR"));
            return CompletableFuture.completedFuture(failed);
        }

        RoleName roleName;
        try {
            roleName = new RoleName(command.request().name());
        } catch (IllegalArgumentException ex) {
            return CompletableFuture.completedFuture(Result.failure(ex.getMessage(), "VALIDATION_ERROR"));
        }

        if (roleRepository.existsByName(roleName)) {
            return CompletableFuture.completedFuture(Result.failure("Role already exists", "CONFLICT"));
        }

        Role role = new Role(new RoleId(UUID.randomUUID()), roleName, command.request().description(), false);
        roleRepository.save(role);
        return CompletableFuture.completedFuture(
                Result.success(new CreateRoleResult(role.getId().getValue(), role.getName().getValue())));
    }
}
