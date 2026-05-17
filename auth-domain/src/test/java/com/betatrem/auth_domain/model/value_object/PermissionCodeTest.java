package com.betatrem.auth_domain.model.value_object;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class PermissionCodeTest {

    @Test
    void constructor_normalizes_to_lowercase() {
        PermissionCode code = new PermissionCode(" USER:READ ");
        Assertions.assertEquals("user:read", code.getValue());
    }

    @Test
    void constructor_rejects_blank_values() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new PermissionCode(" "));
    }
}
