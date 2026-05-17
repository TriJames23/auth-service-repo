package com.betatrem.auth_infrastructure_persistence.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.betatrem.auth_application.port.out.IAuthorizationReadRepository;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.port.out.IPermissionRepository;
import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.auth_application.port.out.IUserRoleRepository;
import com.betatrem.auth_infrastructure_persistence.adapters.JpaAuthorizationReadRepositoryAdapter;
import com.betatrem.auth_infrastructure_persistence.adapters.JpaAuthorizationSubjectVersionRepositoryAdapter;
import com.betatrem.auth_infrastructure_persistence.adapters.JpaPermissionRepositoryAdapter;
import com.betatrem.auth_infrastructure_persistence.adapters.JpaRoleRepositoryAdapter;
import com.betatrem.auth_infrastructure_persistence.adapters.JpaUserRoleRepositoryAdapter;
import com.betatrem.auth_infrastructure_persistence.repositories.AuthorizationSubjectVersionSpringDataRepository;
import com.betatrem.auth_infrastructure_persistence.repositories.PermissionSpringDataRepository;
import com.betatrem.auth_infrastructure_persistence.repositories.RoleSpringDataRepository;
import com.betatrem.auth_infrastructure_persistence.repositories.UserRoleSpringDataRepository;
import com.betatrem.shared_services_infrastructure_jpa.persistence.query_builder.JpqlQueryBuilderFactory;

import jakarta.persistence.EntityManager;

@Configuration
@EntityScan("com.betatrem.auth_infrastructure_persistence")
@EnableJpaRepositories(basePackages = "com.betatrem.auth_infrastructure_persistence")
public class AuthPersistenceConfig {

    @Bean
    public IRoleRepository roleRepository(
            RoleSpringDataRepository roleRepo,
            PermissionSpringDataRepository permissionRepo) {
        return new JpaRoleRepositoryAdapter(roleRepo, permissionRepo);
    }

    @Bean
    public IPermissionRepository permissionRepository(PermissionSpringDataRepository repo) {
        return new JpaPermissionRepositoryAdapter(repo);
    }

    @Bean
    public IUserRoleRepository userRoleRepository(UserRoleSpringDataRepository repo) {
        return new JpaUserRoleRepositoryAdapter(repo);
    }

    @Bean
    public IAuthorizationSubjectVersionRepository authorizationSubjectVersionRepository(
            AuthorizationSubjectVersionSpringDataRepository repo) {
        return new JpaAuthorizationSubjectVersionRepositoryAdapter(repo);
    }

    @Bean
    public IAuthorizationReadRepository authorizationReadRepository(
            EntityManager em,
            JpqlQueryBuilderFactory qbFactory) {
        return new JpaAuthorizationReadRepositoryAdapter(em, qbFactory);
    }
}
