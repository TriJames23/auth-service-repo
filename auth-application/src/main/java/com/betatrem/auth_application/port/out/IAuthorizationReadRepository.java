package com.betatrem.auth_application.port.out;

import java.util.List;

import com.betatrem.auth_application.query.get_authorization_profile.AuthorizationSubjectId;
import com.betatrem.auth_application.read_model.AuthorizationProfileView;
import com.betatrem.shared_kernel_application.abstractions.repositories.IReadRepository;

/**
 * Query-side repository.
 *
 * ADR-013:
 * - Query side returns read models / primitives only
 * - MUST NOT expose domain aggregates.
 */
public interface IAuthorizationReadRepository extends IReadRepository<AuthorizationProfileView, AuthorizationSubjectId> {
    List<AuthorizationSubjectId> findSubjectsByRoleId(String roleId);
}
