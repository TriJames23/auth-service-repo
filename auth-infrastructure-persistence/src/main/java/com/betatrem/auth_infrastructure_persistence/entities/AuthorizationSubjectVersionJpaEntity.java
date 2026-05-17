package com.betatrem.auth_infrastructure_persistence.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "authorization_subject_versions", schema = "auth")
public class AuthorizationSubjectVersionJpaEntity {

    @EmbeddedId
    private AuthorizationSubjectVersionId id;

    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public AuthorizationSubjectVersionId getId() {
        return id;
    }

    public void setId(AuthorizationSubjectVersionId id) {
        this.id = id;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
