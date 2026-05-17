package com.betatrem.auth_domain.model.value_object;

import java.util.List;
import java.util.Locale;

import com.betatrem.shared_kernel_domain.common.ValueObject;

public final class RoleName extends ValueObject {
    private final String value;

    public RoleName(String value) {
        if (value == null) {
            throw new IllegalArgumentException("RoleName cannot be null");
        }

        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("RoleName cannot be blank");
        }
        if (normalized.length() > 120) {
            throw new IllegalArgumentException("RoleName is too long");
        }
        if (!normalized.matches("[A-Z][A-Z0-9_]*")) {
            throw new IllegalArgumentException("RoleName must use uppercase letters, numbers, and underscores only");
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
