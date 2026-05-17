package com.betatrem.auth_application.port.out;

import java.time.Duration;
import java.util.Optional;

import com.betatrem.auth_application.read_model.AuthorizationProfileView;

public interface IAuthorizationProfileCachePort {
    Optional<AuthorizationProfileView> get(String key);

    void put(String key, AuthorizationProfileView profile, Duration ttl);

    void evict(String key);
}
