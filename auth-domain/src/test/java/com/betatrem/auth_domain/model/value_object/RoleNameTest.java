package com.betatrem.auth_domain.model.value_object;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class RoleNameTest {

    @Test
    void constructor_normalizes_to_uppercase() {
        RoleName roleName = new RoleName(" user ");
        Assertions.assertEquals("USER", roleName.getValue());
    }

    @Test
    void constructor_rejects_blank_values() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new RoleName("   "));
    }
}
