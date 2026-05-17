package com.betatrem.auth_application.decision;

import java.util.Locale;
import java.util.Map;

import com.betatrem.auth_application.decision.decide_permission.DecidePermissionRequest;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionResult;
import com.betatrem.auth_application.read_model.AuthorizationProfileView;

public final class AuthorizationDecisionService {

    private final AuthorizationContextRuleRegistry ruleRegistry;

    public AuthorizationDecisionService(AuthorizationContextRuleRegistry ruleRegistry) {
        this.ruleRegistry = ruleRegistry;
    }

    public DecidePermissionResult decide(AuthorizationProfileView profile, DecidePermissionRequest request) {
        if (profile == null) {
            return new DecidePermissionResult(false, "Authorization profile not found");
        }
        if (request == null || request.action() == null || request.action().isBlank()) {
            return new DecidePermissionResult(false, "Missing action");
        }

        String action = request.action().trim().toLowerCase(Locale.ROOT);
        if (!profile.hasPermission(action)) {
            return new DecidePermissionResult(false, "Missing permission");
        }

        Map<String, Object> resource = request.resource() == null ? Map.of() : request.resource();
        return ruleRegistry.evaluate(action, profile.userId(), resource)
                .map(evaluation -> new DecidePermissionResult(evaluation.allowed(), evaluation.reason()))
                .orElseGet(DecidePermissionResult::allow);
    }
}
