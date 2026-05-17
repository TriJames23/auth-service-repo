package com.betatrem.auth_application.decision.decide_permission;

import java.util.ArrayList;
import java.util.List;

import com.betatrem.shared_kernel_application.common.interfaces.validation.IValidator;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationFailure;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationResult;

class DecidePermissionValidator implements IValidator<DecidePermissionQuery> {
    @Override
    public ValidationResult validate(ValidationContext<DecidePermissionQuery> context) {
        var query = context == null ? null : context.getInstance();
        var request = query == null ? null : query.request();
        List<ValidationFailure> errors = new ArrayList<>();
        if (request == null) {
            errors.add(new ValidationFailure("request", "request is required"));
            return new ValidationResult(errors);
        }
        if (request.action() == null || request.action().isBlank()) {
            errors.add(new ValidationFailure("action", "action is required"));
        }
        return new ValidationResult(errors);
    }
}
