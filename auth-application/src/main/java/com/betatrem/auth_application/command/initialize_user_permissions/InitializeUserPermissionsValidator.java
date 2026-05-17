package com.betatrem.auth_application.command.initialize_user_permissions;

import java.util.ArrayList;
import java.util.List;

import com.betatrem.shared_kernel_application.common.interfaces.validation.IValidator;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationFailure;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationResult;

class InitializeUserPermissionsValidator implements IValidator<InitializeUserPermissionsCommand> {
    @Override
    public ValidationResult validate(ValidationContext<InitializeUserPermissionsCommand> context) {
        var command = context.getInstance();
        var request = command == null ? null : command.request();
        List<ValidationFailure> errors = new ArrayList<>();
        if (request == null) {
            errors.add(new ValidationFailure("request", "Required"));
            return new ValidationResult(errors);
        }
        if (request.userId() == null) errors.add(new ValidationFailure("userId", "Required"));
        if (request.tenantId() == null || request.tenantId().isBlank()) errors.add(new ValidationFailure("tenantId", "Required"));
        return new ValidationResult(errors);
    }
}
