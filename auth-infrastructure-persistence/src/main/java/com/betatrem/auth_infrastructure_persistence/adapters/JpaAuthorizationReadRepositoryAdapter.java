package com.betatrem.auth_infrastructure_persistence.adapters;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.betatrem.auth_application.port.out.IAuthorizationReadRepository;
import com.betatrem.auth_application.query.get_authorization_profile.AuthorizationSubjectId;
import com.betatrem.auth_application.read_model.AuthorizationProfileView;
import com.betatrem.auth_domain.model.enums.SystemRole;
import com.betatrem.shared_services_infrastructure_jpa.persistence.query_builder.JpqlQueryBuilder;
import com.betatrem.shared_services_infrastructure_jpa.persistence.query_builder.JpqlQueryBuilderFactory;
import com.betatrem.shared_services_infrastructure_jpa.persistence.repositories.JpaReadRepository;

import jakarta.persistence.EntityManager;

public final class JpaAuthorizationReadRepositoryAdapter extends JpaReadRepository implements IAuthorizationReadRepository {

    private static final String USER_ROLE_ALIAS = "ur";

    public JpaAuthorizationReadRepositoryAdapter(EntityManager em, JpqlQueryBuilderFactory qbFactory) {
        super(em, qbFactory);
    }

    @Override
    public Optional<AuthorizationProfileView> findById(AuthorizationSubjectId id) {
        if (id == null || id.userId() == null || id.userId().isBlank() || id.tenantId() == null || id.tenantId().isBlank()) {
            return Optional.empty();
        }

        UUID userId = UUID.fromString(id.userId());
        String tenantId = id.tenantId().trim();

        List<SystemRole> roles = getRoles(userId, tenantId);
        List<String> permissions = getPermissionCodes(userId, tenantId);
        long version = getCurrentVersion(userId, tenantId);
        if (roles.isEmpty() && permissions.isEmpty() && version == 0L) {
            return Optional.empty();
        }

        return Optional.of(new AuthorizationProfileView(
                id.userId(),
                tenantId,
                roles,
                permissions,
                Map.of(),
                version));
    }

    @Override
    public List<AuthorizationSubjectId> findSubjectsByRoleId(String roleId) {
        if (roleId == null || roleId.isBlank()) {
            return List.of();
        }

        UUID parsedRoleId = UUID.fromString(roleId);
        return em.createQuery(
                        "select ur.id.userId, ur.id.tenantId from UserRoleJpaEntity ur where ur.id.roleId = :roleId",
                        Object[].class)
                .setParameter("roleId", parsedRoleId)
                .getResultList()
                .stream()
                .map(row -> new AuthorizationSubjectId(((UUID) row[0]).toString(), (String) row[1]))
                .toList();
    }

    private List<SystemRole> getRoles(UUID userId, String tenantId) {
        JpqlQueryBuilder qb = qbFactory.create("r.name")
                .from("UserRoleJpaEntity " + USER_ROLE_ALIAS)
                .join("RoleJpaEntity r ON r.id = " + USER_ROLE_ALIAS + ".id.roleId");
        qb.where(qb.eq(USER_ROLE_ALIAS + ".id.userId", userId));
        qb.where(qb.eq(USER_ROLE_ALIAS + ".id.tenantId", tenantId));
        qb.orderBy("r.name");

        return list(qb.build(), String.class).stream()
                .map(SystemRole::fromWireValue)
                .flatMap(Optional::stream)
                .toList();
    }

    private List<String> getPermissionCodes(UUID userId, String tenantId) {
        JpqlQueryBuilder qb = qbFactory.create("DISTINCT p.code")
                .from("UserRoleJpaEntity " + USER_ROLE_ALIAS)
                .join("RoleJpaEntity r ON r.id = " + USER_ROLE_ALIAS + ".id.roleId")
                .join("r.permissions p");
        qb.where(qb.eq(USER_ROLE_ALIAS + ".id.userId", userId));
        qb.where(qb.eq(USER_ROLE_ALIAS + ".id.tenantId", tenantId));
        qb.orderBy("p.code");

        return list(qb.build(), String.class);
    }

    private long getCurrentVersion(UUID userId, String tenantId) {
        return em.createQuery(
                        "select v.version from AuthorizationSubjectVersionJpaEntity v " +
                                "where v.id.userId = :userId and v.id.tenantId = :tenantId",
                        Long.class)
                .setParameter("userId", userId)
                .setParameter("tenantId", tenantId)
                .getResultStream()
                .findFirst()
                .orElse(0L);
    }
}
