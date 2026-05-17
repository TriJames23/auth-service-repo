package com.betatrem.auth_application.query.check_permission;

import com.betatrem.shared_kernel_application.common.interfaces.read_model.IReadModel;

public record CheckPermissionResult(boolean allowed) implements IReadModel {
}
