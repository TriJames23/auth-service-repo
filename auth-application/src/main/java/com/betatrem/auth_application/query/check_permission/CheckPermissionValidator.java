package com.betatrem.auth_application.query.check_permission;

import java.util.ArrayList;
import java.util.List;

import com.betatrem.shared_kernel_application.common.interfaces.validation.IValidator;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationFailure;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationResult;

class CheckPermissionValidator implements IValidator<CheckPermissionQuery> {
    @Override
    public ValidationResult validate(ValidationContext<CheckPermissionQuery> context) {
        var query = context.getInstance();
        var request = query == null ? null : query.request();
        List<ValidationFailure> errors = new ArrayList<>();
        if (request == null || request.permissionCode() == null || request.permissionCode().isBlank()) {
            errors.add(new ValidationFailure("permissionCode", "Required"));
        }
        return new ValidationResult(errors);
    }
}
