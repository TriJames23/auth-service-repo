package com.betatrem.auth_domain.model.entity;

import com.betatrem.auth_domain.model.value_object.PermissionId;
import com.betatrem.auth_domain.model.value_object.PermissionCode;
import com.betatrem.shared_kernel_domain.common.EntityBase;

public final class Permission extends EntityBase<PermissionId> {
    private final PermissionCode code;
    private final String description;

    public Permission(PermissionId id, PermissionCode code, String description) {
        super(id);
        if (code == null) {
            throw new IllegalArgumentException("PermissionCode is required");
        }
        this.code = code;
        this.description = description;
    }

    public PermissionId getId() {
        return id;
    }

    public PermissionCode getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
