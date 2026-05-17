package com.betatrem.auth_application.port.out;

import java.util.Optional;

import com.betatrem.auth_domain.model.enums.SystemRole;
import com.betatrem.auth_domain.model.aggregate.Role;
import com.betatrem.auth_domain.model.value_object.RoleId;
import com.betatrem.auth_domain.model.value_object.RoleName;
import com.betatrem.shared_kernel_application.abstractions.repositories.IAggregateRepository;

public interface IRoleRepository extends IAggregateRepository<Role, RoleId> {
    Optional<Role> findByName(RoleName name);
    Optional<Role> findBySystemRole(SystemRole role);
    boolean existsByName(RoleName name);

    @Override
    default void delete(Role aggregate) {
        throw new UnsupportedOperationException("Role deletion is not exposed in this service flow");
    }
}
