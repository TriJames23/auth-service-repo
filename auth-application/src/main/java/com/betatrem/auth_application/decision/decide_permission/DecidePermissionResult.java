package com.betatrem.auth_application.decision.decide_permission;

import com.betatrem.shared_kernel_application.common.interfaces.read_model.IReadModel;

public record DecidePermissionResult(
        boolean allowed,
        String reason) implements IReadModel {

    public static DecidePermissionResult allow() {
        return new DecidePermissionResult(true, null);
    }
}
