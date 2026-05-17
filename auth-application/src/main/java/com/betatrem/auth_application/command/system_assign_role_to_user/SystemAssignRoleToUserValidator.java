package com.betatrem.auth_application.command.system_assign_role_to_user;

import java.util.ArrayList;
import java.util.List;

import com.betatrem.shared_kernel_application.common.interfaces.validation.IValidator;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationFailure;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationResult;

class SystemAssignRoleToUserValidator implements IValidator<SystemAssignRoleToUserCommand> {
    @Override
    public ValidationResult validate(ValidationContext<SystemAssignRoleToUserCommand> context) {
        var command = context == null ? null : context.getInstance();
        var request = command == null ? null : command.request();
        List<ValidationFailure> errors = new ArrayList<>();
        if (request == null) {
            errors.add(new ValidationFailure("request", "request is required"));
            return new ValidationResult(errors);
        }
        if (request.userId() == null) {
            errors.add(new ValidationFailure("userId", "userId is required"));
        }
        if (request.tenantId() == null || request.tenantId().isBlank()) {
            errors.add(new ValidationFailure("tenantId", "tenantId is required"));
        }
        if (request.role() == null) {
            errors.add(new ValidationFailure("role", "role is required"));
        }
        return new ValidationResult(errors);
    }
}
