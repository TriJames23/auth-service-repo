package com.betatrem.auth_infrastructure.config;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserCommand;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserHandlerFactory;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserResult;
import com.betatrem.auth_application.command.create_role.CreateRoleCommand;
import com.betatrem.auth_application.command.create_role.CreateRoleHandlerFactory;
import com.betatrem.auth_application.command.create_role.CreateRoleResult;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleCommand;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleHandlerFactory;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleResult;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsCommand;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsHandlerFactory;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsResult;
import com.betatrem.auth_application.command.system_assign_role_to_user.SystemAssignRoleToUserCommand;
import com.betatrem.auth_application.command.system_assign_role_to_user.SystemAssignRoleToUserHandlerFactory;
import com.betatrem.auth_application.command.system_assign_role_to_user.SystemAssignRoleToUserResult;
import com.betatrem.auth_application.decision.AuthorizationContextRuleRegistry;
import com.betatrem.auth_application.decision.AuthorizationDecisionService;
import com.betatrem.auth_application.decision.AuthorizationProfileResolver;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionHandlerFactory;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionQuery;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionResult;
import com.betatrem.auth_application.port.out.IAuthorizationProfileCachePort;
import com.betatrem.auth_application.port.out.IAuthorizationReadRepository;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IPermissionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.auth_application.query.check_permission.CheckPermissionHandlerFactory;
import com.betatrem.auth_application.query.check_permission.CheckPermissionQuery;
import com.betatrem.auth_application.query.check_permission.CheckPermissionResult;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileHandlerFactory;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileQuery;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileResult;
import com.betatrem.auth_application.read_model.AuthorizationProfileView;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.IQueryHandler;
import com.betatrem.shared_kernel_application.common.interfaces.excution_context.IExecutionContext;
import com.betatrem.shared_kernel_application.common.models.results.Result;
import com.betatrem.shared_services_infrastructure_redis.core.ICacheProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.betatrem.shared_services_infrastructure_mediator.locking.ICommandDistributedLockStrategy;
import com.betatrem.shared_services_infrastructure_mediator.locking.LockKeyUtils;
import com.betatrem.shared_services_infrastructure_mediator.locking.SimpleCommandDistributedLockStrategy;

@Configuration
public class AuthWiringConfig {

    @Bean
    public AuthorizationContextRuleRegistry authorizationContextRuleRegistry() {
        return new AuthorizationContextRuleRegistry();
    }

    @Bean
    public AuthorizationDecisionService authorizationDecisionService(
            AuthorizationContextRuleRegistry ruleRegistry) {
        return new AuthorizationDecisionService(ruleRegistry);
    }

    @Bean
    public AuthorizationProfileResolver authorizationProfileResolver(
            IAuthorizationReadRepository readRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            IAuthorizationProfileCachePort cachePort) {
        return new AuthorizationProfileResolver(readRepository, subjectVersionRepository, cachePort);
    }

    @Bean
    @ConditionalOnBean(ICacheProvider.class)
    public IAuthorizationProfileCachePort redisAuthorizationProfileCachePort(ICacheProvider<Object> cacheProvider) {
        return new RedisAuthorizationProfileCachePort(cacheProvider);
    }

    @Bean
    @ConditionalOnMissingBean(ICacheProvider.class)
    public IAuthorizationProfileCachePort inMemoryAuthorizationProfileCachePort() {
        return new InMemoryAuthorizationProfileCachePort();
    }

    // Handlers (Command side)
    @Bean
    public ICommandHandler<CreateRoleCommand, Result<CreateRoleResult>> createRoleHandler(
            IRoleRepository roleRepository) {
        return CreateRoleHandlerFactory.create(roleRepository);
    }

    @Bean
    public ICommandDistributedLockStrategy<CreateRoleCommand> createRoleDistributedLockStrategy() {
        return new SimpleCommandDistributedLockStrategy<>(
                CreateRoleCommand.class,
                command -> List.of("auth:role-name:" + LockKeyUtils.fingerprint(command.request().name())));
    }

    @Bean
    public ICommandHandler<GrantPermissionToRoleCommand, Result<GrantPermissionToRoleResult>> grantPermissionToRoleHandler(
            IRoleRepository roleRepository,
            IPermissionRepository permissionRepository,
            IAuthorizationReadRepository authorizationReadRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return GrantPermissionToRoleHandlerFactory.create(
                roleRepository,
                permissionRepository,
                authorizationReadRepository,
                subjectVersionRepository,
                profileResolver);
    }

    @Bean
    public ICommandDistributedLockStrategy<GrantPermissionToRoleCommand> grantPermissionToRoleDistributedLockStrategy() {
        return new SimpleCommandDistributedLockStrategy<>(
                GrantPermissionToRoleCommand.class,
                command -> List.of(authRoleLockKey(command.request().roleId())));
    }

    @Bean
    public ICommandHandler<AssignRoleToUserCommand, Result<AssignRoleToUserResult>> assignRoleToUserHandler(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return AssignRoleToUserHandlerFactory.create(
                userRoleRepository,
                roleRepository,
                subjectVersionRepository,
                profileResolver);
    }

    @Bean
    public ICommandDistributedLockStrategy<AssignRoleToUserCommand> assignRoleToUserDistributedLockStrategy() {
        return new SimpleCommandDistributedLockStrategy<>(
                AssignRoleToUserCommand.class,
                command -> List.of(authSubjectLockKey(command.request().userId(), command.request().tenantId())));
    }

    @Bean
    public ICommandHandler<SystemAssignRoleToUserCommand, Result<SystemAssignRoleToUserResult>> systemAssignRoleToUserHandler(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return SystemAssignRoleToUserHandlerFactory.create(
                userRoleRepository,
                roleRepository,
                subjectVersionRepository,
                profileResolver);
    }

    @Bean
    public ICommandDistributedLockStrategy<SystemAssignRoleToUserCommand> systemAssignRoleToUserDistributedLockStrategy() {
        return new SimpleCommandDistributedLockStrategy<>(
                SystemAssignRoleToUserCommand.class,
                command -> List.of(authSubjectLockKey(command.request().userId(), command.request().tenantId())));
    }

    @Bean
    public ICommandHandler<InitializeUserPermissionsCommand, Result<InitializeUserPermissionsResult>> initializeUserPermissionsHandler(
            IUserRoleRepository userRoleRepository,
            IRoleRepository roleRepository,
            IAuthorizationSubjectVersionRepository subjectVersionRepository,
            AuthorizationProfileResolver profileResolver) {
        return InitializeUserPermissionsHandlerFactory.create(
                userRoleRepository,
                roleRepository,
                subjectVersionRepository,
                profileResolver);
    }

    @Bean
    public ICommandDistributedLockStrategy<InitializeUserPermissionsCommand> initializeUserPermissionsDistributedLockStrategy() {
        return new SimpleCommandDistributedLockStrategy<>(
                InitializeUserPermissionsCommand.class,
                command -> List.of(authSubjectLockKey(command.request().userId(), command.request().tenantId())));
    }

    // Handlers (Query side)
    @Bean
    public IQueryHandler<CheckPermissionQuery, Result<CheckPermissionResult>> checkPermissionHandler(
            AuthorizationProfileResolver profileResolver,
            AuthorizationDecisionService decisionService,
            IExecutionContext executionContext) {
        return CheckPermissionHandlerFactory.create(profileResolver, decisionService, executionContext);
    }

    @Bean
    public IQueryHandler<DecidePermissionQuery, Result<DecidePermissionResult>> decidePermissionHandler(
            AuthorizationProfileResolver profileResolver,
            AuthorizationDecisionService decisionService,
            IExecutionContext executionContext) {
        return DecidePermissionHandlerFactory.create(profileResolver, decisionService, executionContext);
    }

    @Bean
    public IQueryHandler<GetAuthorizationProfileQuery, Result<GetAuthorizationProfileResult>> getAuthorizationProfileHandler(
            AuthorizationProfileResolver profileResolver,
            IExecutionContext executionContext) {
        return GetAuthorizationProfileHandlerFactory.create(profileResolver, executionContext);
    }

    private static final class InMemoryAuthorizationProfileCachePort implements IAuthorizationProfileCachePort {
        private final ConcurrentHashMap<String, CacheEntry> entries = new ConcurrentHashMap<>();

        @Override
        public Optional<AuthorizationProfileView> get(String key) {
            CacheEntry entry = entries.get(key);
            if (entry == null) {
                return Optional.empty();
            }
            if (entry.expiresAt().isBefore(Instant.now())) {
                entries.remove(key);
                return Optional.empty();
            }
            return Optional.of(entry.value());
        }

        @Override
        public void put(String key, AuthorizationProfileView value, Duration ttl) {
            entries.put(key, new CacheEntry(value, Instant.now().plus(ttl)));
        }

        @Override
        public void evict(String key) {
            entries.remove(key);
        }

        private record CacheEntry(AuthorizationProfileView value, Instant expiresAt) {
        }
    }

    private static final class RedisAuthorizationProfileCachePort implements IAuthorizationProfileCachePort {
        private final ICacheProvider<Object> cacheProvider;

        private RedisAuthorizationProfileCachePort(ICacheProvider<Object> cacheProvider) {
            this.cacheProvider = cacheProvider;
        }

        @Override
        public Optional<AuthorizationProfileView> get(String key) {
            return cacheProvider.get(key)
                    .filter(AuthorizationProfileView.class::isInstance)
                    .map(AuthorizationProfileView.class::cast);
        }

        @Override
        public void put(String key, AuthorizationProfileView value, Duration ttl) {
            cacheProvider.put(key, value, ttl);
        }

        @Override
        public void evict(String key) {
            cacheProvider.evict(key);
        }
    }

    private static String authRoleLockKey(UUID roleId) {
        return roleId == null ? "auth:role:missing" : "auth:role:" + roleId;
    }

    private static String authSubjectLockKey(UUID userId, String tenantId) {
        return "auth:subject:" + LockKeyUtils.fingerprint(tenantId)
                + ":" + (userId == null ? "missing" : userId);
    }
}
