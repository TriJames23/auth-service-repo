package com.betatrem.auth_application.query.get_authorization_profile;

import java.util.List;

import com.betatrem.shared_kernel_application.common.interfaces.validation.IValidator;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationContext;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationFailure;
import com.betatrem.shared_kernel_application.common.models.validation.ValidationResult;

class GetAuthorizationProfileValidator implements IValidator<GetAuthorizationProfileQuery> {
    @Override
    public ValidationResult validate(ValidationContext<GetAuthorizationProfileQuery> context) {
        var query = context.getInstance();
        if (query == null || query.request() == null) {
            return new ValidationResult(List.of(new ValidationFailure("request", "Required")));
        }
        return new ValidationResult(List.of());
    }
}
