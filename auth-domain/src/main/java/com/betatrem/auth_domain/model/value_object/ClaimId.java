package com.betatrem.auth_domain.model.value_object;

import java.util.List;
import java.util.UUID;

import com.betatrem.shared_kernel_domain.common.ValueObject;

public final class ClaimId extends ValueObject {
    private final UUID value;

    public ClaimId(UUID value) {
        if (value == null) {
            throw new IllegalArgumentException("ClaimId cannot be null");
        }
        this.value = value;
    }

    public UUID getValue() {
        return value;
    }

    @Override
    protected List<Object> getEqualityComponents() {
        return List.of(value);
    }
}
