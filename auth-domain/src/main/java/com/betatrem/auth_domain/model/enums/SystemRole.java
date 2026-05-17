package com.betatrem.auth_domain.model.enums;

import java.util.Locale;
import java.util.Optional;

import com.betatrem.auth_domain.model.value_object.RoleName;

public enum SystemRole {
    ADMIN,
    USER,
    SELLER;

    public RoleName toRoleName() {
        return new RoleName(name());
    }

    public static Optional<SystemRole> fromRoleName(RoleName roleName) {
        if (roleName == null) {
            return Optional.empty();
        }
        return fromWireValue(roleName.getValue());
    }

    public static Optional<SystemRole> fromWireValue(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(SystemRole.valueOf(value.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
