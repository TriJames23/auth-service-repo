package com.betatrem.auth_application.command.grant_permission_to_role;

import java.util.ArrayList;
import java.util.List;

import com.betatrem.shared_kernel_application.common.interfaces.validation.IValidator;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationFailure;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationResult;

class GrantPermissionToRoleValidator implements IValidator<GrantPermissionToRoleCommand> {
    @Override
    public ValidationResult validate(ValidationContext<GrantPermissionToRoleCommand> context) {
        var command = context.getInstance();
        var request = command == null ? null : command.request();
        List<ValidationFailure> errors = new ArrayList<>();
        if (request == null) {
            errors.add(new ValidationFailure("request", "Required"));
            return new ValidationResult(errors);
        }
        if (request.roleId() == null) errors.add(new ValidationFailure("roleId", "Required"));
        if (request.permissionCode() == null || request.permissionCode().isBlank()) errors.add(new ValidationFailure("permissionCode", "Required"));
        return new ValidationResult(errors);
    }
}
