package com.betatrem.auth_domain.model.entity;

import com.betatrem.auth_domain.model.value_object.ClaimId;
import com.betatrem.shared_kernel_domain.common.EntityBase;

public final class Claim extends EntityBase<ClaimId> {
    private final String key;
    private final String value;

    public Claim(ClaimId id, String key, String value) {
        super(id);
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }
}
