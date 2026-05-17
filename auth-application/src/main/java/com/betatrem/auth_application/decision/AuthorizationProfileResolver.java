package com.betatrem.auth_application.decision;

import java.time.Duration;
import java.util.Optional;

import com.betatrem.auth_application.port.out.IAuthorizationProfileCachePort;
import com.betatrem.auth_application.port.out.IAuthorizationReadRepository;
import com.betatrem.auth_application.port.out.IAuthorizationSubjectVersionRepository;
import com.betatrem.auth_application.query.get_authorization_profile.AuthorizationSubjectId;
import com.betatrem.auth_application.read_model.AuthorizationProfileView;

public final class AuthorizationProfileResolver {

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final IAuthorizationReadRepository readRepository;
    private final IAuthorizationSubjectVersionRepository versionRepository;
    private final IAuthorizationProfileCachePort cachePort;

    public AuthorizationProfileResolver(
            IAuthorizationReadRepository readRepository,
            IAuthorizationSubjectVersionRepository versionRepository,
            IAuthorizationProfileCachePort cachePort) {
        this.readRepository = readRepository;
        this.versionRepository = versionRepository;
        this.cachePort = cachePort;
    }

    public AuthorizationProfileView resolve(String userId, String tenantId) {
        long currentVersion = versionRepository.getCurrentVersion(userId, tenantId);
        String cacheKey = cacheKey(userId, tenantId);
        Optional<AuthorizationProfileView> cached = cachePort.get(cacheKey);
        if (cached.isPresent() && cached.get().version() == currentVersion) {
            return cached.get();
        }

        AuthorizationProfileView resolved = readRepository.findById(new AuthorizationSubjectId(userId, tenantId))
                .map(profile -> profile.version() == currentVersion
                        ? profile
                        : new AuthorizationProfileView(
                                profile.userId(),
                                profile.tenantId(),
                                profile.roles(),
                                profile.permissions(),
                                profile.claims(),
                                currentVersion))
                .orElseGet(() -> AuthorizationProfileView.empty(userId, tenantId, currentVersion));

        cachePort.put(cacheKey, resolved, CACHE_TTL);
        return resolved;
    }

    public void evict(String userId, String tenantId) {
        cachePort.evict(cacheKey(userId, tenantId));
    }

    public static String cacheKey(String userId, String tenantId) {
        return "authz_profile:" + tenantId + ":" + userId;
    }
}
