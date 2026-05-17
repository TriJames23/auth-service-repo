package com.betatrem.auth_application.command.grant_permission_to_role;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationReadRepository;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IPermissionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_domain.model.value_object.PermissionCode;
import com.betatrem.auth_domain.model.value_object.PermissionId;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

class GrantPermissionToRoleCommandHandler
        implements ICommandHandler<GrantPermissionToRoleCommand, Result<GrantPermissionToRoleResult>> {

    private final IRoleRepository roleRepository;
    private final IPermissionRepository permissionRepository;
    private final IAuthorizationReadRepository authorizationReadRepository;
    private final IAuthorizationSubjectVersionRepository subjectVersionRepository;
    private final AuthorizationProfileResolver profileResolver;

    private final GrantPermissionToRoleValidator validator;

    GrantPermissionToRoleCommandHandler(
            IRoleRepository roleRepository,
            IPermissionRepository permissionRepository,
            IAuthorizationReadRepository authorizationReadRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver,
            GrantPermissionToRoleValidator validator) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.authorizationReadRepository = authorizationReadRepository;
        this.subjectVersionRepository = subjectVersionRepository;
        this.profileResolver = profileResolver;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<GrantPermissionToRoleResult>> handle(GrantPermissionToRoleCommand command) {
        var validation = validator.validate(new com.betatrem.shared_kernel_application.common.models.validation.ValidationContext<>(command));
        if (!validation.isValid()) {
            return CompletableFuture.completedFuture(Result.failure(validation.getErrors().get(0).getMessage(), "VALIDATION_ERROR"));
        }

        UUID roleId = command.request().roleId();
        String code = command.request().permissionCode();

        var role = roleRepository.findById(new RoleId(roleId))
                .orElse(null);
        if (role == null) {
            return CompletableFuture.completedFuture(Result.failure("Role not found", "NOT_FOUND"));
        }

        PermissionCode permissionCode;
        try {
            permissionCode = new PermissionCode(code);
        } catch (IllegalArgumentException ex) {
            return CompletableFuture.completedFuture(Result.failure(ex.getMessage(), "VALIDATION_ERROR"));
        }

        PermissionId permissionId = permissionRepository.getOrCreate(permissionCode);
        role.addPermission(permissionId);
        roleRepository.save(role);
        authorizationReadRepository.findSubjectsByRoleId(roleId.toString()).forEach(subject -> {
            subjectVersionRepository.bumpVersion(subject.userId(), subject.tenantId());
            profileResolver.evict(subject.userId(), subject.tenantId());
        });

        return CompletableFuture.completedFuture(
                Result.success(new GrantPermissionToRoleResult(roleId, permissionCode.getValue())));
    }
}
