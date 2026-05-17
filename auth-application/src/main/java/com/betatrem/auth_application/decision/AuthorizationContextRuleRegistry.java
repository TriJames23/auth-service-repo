package com.betatrem.auth_application.decision;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * Lightweight ABAC rule registry.
 *
 * Rules stay inside application because they are authorization business logic, but they only
 * evaluate caller-provided resource context and never fetch cross-service state.
 */
public final class AuthorizationContextRuleRegistry {

    private static final String OWNER_ID = "ownerId";
    private static final Set<String> OWNER_MATCH_ACTIONS = Set.of(
            "seller:apply",
            "shop:create",
            "shop:publish-online",
            "shop:temporarily-cease",
            "shop:permanently-cease",
            "shop:update-branding",
            "product:update",
            "product:delete",
            "shop:update",
            "shop:delete",
            "shop:manage");

    private final Map<String, BiFunction<String, Map<String, Object>, DecisionEvaluation>> rules;

    public AuthorizationContextRuleRegistry() {
        this.rules = OWNER_MATCH_ACTIONS.stream()
                .collect(java.util.stream.Collectors.toUnmodifiableMap(
                        action -> action,
                        ignored -> this::evaluateOwnerMatch));
    }

    public Optional<DecisionEvaluation> evaluate(String action, String userId, Map<String, Object> resource) {
        if (action == null || action.isBlank()) {
            return Optional.empty();
        }
        var rule = rules.get(action.trim().toLowerCase(Locale.ROOT));
        if (rule == null) {
            return Optional.empty();
        }
        return Optional.of(rule.apply(userId, resource == null ? Map.of() : resource));
    }

    private DecisionEvaluation evaluateOwnerMatch(String userId, Map<String, Object> resource) {
        if (userId == null || userId.isBlank()) {
            return DecisionEvaluation.deny("Missing subject");
        }
        Object ownerId = resource.get(OWNER_ID);
        if (ownerId == null || ownerId.toString().isBlank()) {
            return DecisionEvaluation.deny("Missing resource.ownerId");
        }
        return userId.equals(ownerId.toString().trim())
                ? DecisionEvaluation.allow()
                : DecisionEvaluation.deny("Not owner");
    }

    public record DecisionEvaluation(boolean allowed, String reason) {
        public static DecisionEvaluation allow() {
            return new DecisionEvaluation(true, null);
        }

        public static DecisionEvaluation deny(String reason) {
            return new DecisionEvaluation(false, reason);
        }
    }
}
