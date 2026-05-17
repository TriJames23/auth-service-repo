package com.betatrem.auth_application.port.out;

import java.util.Optional;

import com.betatrem.auth_domain.model.value_object.PermissionCode;
import com.betatrem.auth_domain.model.value_object.PermissionId;

/**
 * Service-specific domain support port.
 *
 * <p>This port does not extend a kernel aggregate/read semantic base because it models permission
 * lookup/bootstrap support rather than aggregate lifecycle or stable read-model projection access.
 */
public interface IPermissionRepository {
    Optional<PermissionId> findIdByCode(PermissionCode code);
    PermissionId getOrCreate(PermissionCode code);
}
