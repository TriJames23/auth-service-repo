package com.betatrem.auth_infrastructure.constants;

import java.util.UUID;

/**
 * Stable IDs for seeded authorization data.
 *
 * These IDs are inserted by Flyway migrations in auth-infrastructure (db/migration).
 * Keeping them stable allows transport adapters (infrastructure) to refer to them without
 * querying repositories.
 */
public final class AuthSeedConstants {

    private AuthSeedConstants() {
    }

    public static final UUID USER_ROLE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    public static final UUID PERM_IDENTITY_PROFILE_UPDATE_ID = UUID.fromString("22222222-2222-2222-2222-222222222201");
    public static final UUID PERM_IDENTITY_AVATAR_UPLOAD_ID = UUID.fromString("22222222-2222-2222-2222-222222222202");
    public static final UUID PERM_IDENTITY_AVATAR_UPDATE_ID = UUID.fromString("22222222-2222-2222-2222-222222222203");

    public static final UUID PERM_IDENTITY_ADMIN_USER_MANAGE_ID = UUID.fromString("33333333-3333-3333-3333-333333333301");
}

