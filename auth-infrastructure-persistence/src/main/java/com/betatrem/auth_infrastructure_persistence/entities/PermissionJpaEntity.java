package com.betatrem.auth_infrastructure_persistence.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import com.betatrem.shared_services_infrastructure_jpa.data.DataEntity;

@Entity
@Table(name = "permissions", schema = "auth")
public class PermissionJpaEntity extends DataEntity<UUID> {

    public void setIdValue(UUID id) {
        super.setId(id);
    }

    @Column(nullable = false, unique = true, length = 200)
    private String code;

    @Column(length = 255)
    private String description;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
