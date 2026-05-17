package com.betatrem.auth_contract.v1.commands;

public record AssignRoleToUserPayload(
        String userId,
        String tenantId,
        String role) {
}
