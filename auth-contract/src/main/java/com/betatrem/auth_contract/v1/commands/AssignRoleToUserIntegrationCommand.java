package com.betatrem.auth_contract.v1.commands;

import java.time.Instant;
import java.util.Optional;

import com.betatrem.shared_kernel_contract.interfaces.IIntegrationCommand;

public record AssignRoleToUserIntegrationCommand(
        String id,
        String correlationId,
        Instant occurredAt,
        String payloadJson,
        Optional<String> causationId,
        Optional<String> tenantId) implements IIntegrationCommand {

    public static final String TYPE = "auth.assign-role-to-user";

    public AssignRoleToUserIntegrationCommand(String id, String correlationId, String payloadJson) {
        this(id, correlationId, Instant.now(), payloadJson, Optional.empty(), Optional.empty());
    }

    @Override
    public String type() {
        return TYPE;
    }
}
