package com.betatrem.auth_domain.model.value_object;

import java.util.List;
import java.util.Locale;

import com.betatrem.shared_kernel_domain.common.ValueObject;

public final class PermissionCode extends ValueObject {
    private final String value;

    public PermissionCode(String value) {
        if (value == null) {
            throw new IllegalArgumentException("PermissionCode cannot be null");
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("PermissionCode cannot be blank");
        }
        if (normalized.length() > 200) {
            throw new IllegalArgumentException("PermissionCode is too long");
        }
        if (!normalized.matches("[a-z][a-z0-9._-]*:[a-z][a-z0-9._-]*")) {
            throw new IllegalArgumentException("PermissionCode must use canonical resource:action format");
        }
        this.value = normalized;
    }

    public String getValue() {
        return value;
    }

    @Override
    protected List<Object> getEqualityComponents() {
        return List.of(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
