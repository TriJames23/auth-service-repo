package com.betatrem.auth_application.command.create_role;

import java.util.ArrayList;
import java.util.List;

import com.betatrem.shared_kernel_application.common.models.validation.ValidationResult;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationFailure;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;

final class CreateRoleValidator {
    ValidationResult validate(ValidationContext<CreateRoleCommand> ctx) {
        List<ValidationFailure> errors = new ArrayList<>();
        CreateRoleCommand cmd = ctx != null ? ctx.getInstance() : null;
        if (cmd == null || cmd.request() == null) {
            errors.add(new ValidationFailure("request", "Required"));
            return new ValidationResult(errors);
        }
        if (cmd.request().name() == null || cmd.request().name().isBlank()) {
            errors.add(new ValidationFailure("name", "Required"));
        }
        return new ValidationResult(errors);
    }
}

