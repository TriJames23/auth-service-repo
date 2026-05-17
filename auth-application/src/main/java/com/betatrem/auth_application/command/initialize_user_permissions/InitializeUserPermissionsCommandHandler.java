package com.betatrem.auth_application.command.initialize_user_permissions;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.auth_domain.model.aggregate.Role;
import com.betatrem.auth_domain.model.enums.SystemRole;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

class InitializeUserPermissionsCommandHandler
        implements ICommandHandler<InitializeUserPermissionsCommand, Result<InitializeUserPermissionsResult>> {

    private static final Logger log = LoggerFactory.getLogger(InitializeUserPermissionsCommandHandler.class);

    private final IUserRoleRepository userRoleRepository;
    private final IRoleRepository roleRepository;
    private final IAuthorizationSubjectVersionRepository subjectVersionRepository;
    private final AuthorizationProfileResolver profileResolver;
    private final InitializeUserPermissionsValidator validator;

    InitializeUserPermissionsCommandHandler(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver,
            InitializeUserPermissionsValidator validator) {
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
        this.subjectVersionRepository = subjectVersionRepository;
        this.profileResolver = profileResolver;
        this.validator = validator;
    }

    @Override
    public CompletableFuture<Result<InitializeUserPermissionsResult>> handle(InitializeUserPermissionsCommand command) {
        System.out.println(">>> [DIAGNOSTIC] InitializeUserPermissionsCommandHandler.handle() START");
        log.info("Handling InitializeUserPermissionsCommand: userId={}, tenantId={}", 
            command.request().userId(), command.request().tenantId());
            
        var validation = validator.validate(new com.betatrem.shared_kernel_application.common.models.validation.ValidationContext<>(command));
        if (!validation.isValid()) {
            log.warn("Validation failed for InitializeUserPermissionsCommand: {}", validation.getErrors());
            return CompletableFuture.completedFuture(Result.failure(validation.getErrors().get(0).getMessage(), "VALIDATION_ERROR"));
        }

        UUID userId = command.request().userId();
        String tenantId = command.request().tenantId();

        SystemRole defaultRole = SystemRole.USER;
        log.info("Resolving default role: {}", defaultRole);
        Role role = roleRepository.findBySystemRole(defaultRole).orElseGet(() -> {
            log.info("Default role {} not found, creating it...", defaultRole);
            Role created = new Role(new RoleId(UUID.randomUUID()), defaultRole.toRoleName(), null, false);
            roleRepository.save(created);
            return created;
        });

        log.info("Assigning role {} to user {}", role.getId(), userId);
        userRoleRepository.assignRole(userId, tenantId, role.getId());
        System.out.println(">>> [DIAGNOSTIC] InitializeUserPermissionsCommandHandler: Role assigned to repo");
        
        log.info("Bumping version for user {}", userId);
        subjectVersionRepository.bumpVersion(userId.toString(), tenantId);
        
        log.info("Evicting cache for user {}", userId);
        profileResolver.evict(userId.toString(), tenantId);

        log.info("InitializeUserPermissionsCommand handled successfully");
        return CompletableFuture.completedFuture(
                Result.success(new InitializeUserPermissionsResult(userId, tenantId, defaultRole)));
    }
}
