package com.betatrem.auth_infrastructure_messaging.config;

import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.betatrem.auth_application.command.system_assign_role_to_user.SystemAssignRoleToUserCommand;
import com.betatrem.auth_application.command.system_assign_role_to_user.SystemAssignRoleToUserRequest;
import com.betatrem.auth_contract.v1.commands.AssignRoleToUserIntegrationCommand;
import com.betatrem.auth_contract.v1.commands.AssignRoleToUserPayload;
import com.betatrem.auth_domain.model.enums.SystemRole;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommand;
import com.betatrem.shared_kernel_application.common.interfaces.bus.IIntegrationCommandTypeRegistry;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class AuthIntegrationCommandConfig {

    @Bean
    public IIntegrationCommandTypeRegistry integrationCommandTypeRegistry(ObjectMapper objectMapper) {
        return (commandType, payloadJson) -> switch (commandType) {
            case AssignRoleToUserIntegrationCommand.TYPE -> deserializeAssignRole(payloadJson, objectMapper);
            default -> Optional.empty();
        };
    }

    private Optional<ICommand<?>> deserializeAssignRole(String payloadJson, ObjectMapper objectMapper) {
        AssignRoleToUserPayload payload = deserialize(payloadJson, objectMapper, AssignRoleToUserPayload.class).orElse(null);
        if (payload == null) {
            return Optional.empty();
        }

        UUID userId = parseUuid(payload.userId());
        String tenantId = payload.tenantId();
        SystemRole role = parseRole(payload.role());
        if (userId == null || tenantId == null || tenantId.isBlank() || role == null) {
            return Optional.empty();
        }

        return Optional.of(new SystemAssignRoleToUserCommand(new SystemAssignRoleToUserRequest(userId, tenantId, role)));
    }

    private UUID parseUuid(String raw) {
        try {
            return raw == null || raw.isBlank() ? null : UUID.fromString(raw);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private SystemRole parseRole(String raw) {
        try {
            return raw == null || raw.isBlank() ? null : SystemRole.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private <TPayload> Optional<TPayload> deserialize(
            String payloadJson,
            ObjectMapper objectMapper,
            Class<TPayload> payloadType) {
        if (payloadJson == null || payloadJson.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(payloadJson, payloadType));
        } catch (JacksonException ex) {
            return Optional.empty();
        }
    }
}
