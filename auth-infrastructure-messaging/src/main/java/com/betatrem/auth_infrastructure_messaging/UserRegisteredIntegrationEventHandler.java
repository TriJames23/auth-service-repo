package com.betatrem.auth_infrastructure_messaging;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsCommand;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsRequest;
import com.betatrem.auth_application.command.initialize_user_permissions.InitializeUserPermissionsResult;
import com.betatrem.identity_contract.v1.events.UserRegisteredIntegrationEvent;
import com.betatrem.identity_contract.v1.events.payloads.UserRegisteredPayload;
import com.betatrem.shared_kernel_application.common.interfaces.bus.ICommandBus;
import com.betatrem.shared_kernel_application.common.interfaces.event.IIntegrationEventHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

/**
 * Integration handler: Identity -> Auth.
 *
 * Transport adapter rule (ADR-013 / guardrail):
 * - MUST only call the application boundary via ICommandBus.
 * - No direct repository access here.
 */
public final class UserRegisteredIntegrationEventHandler
        implements IIntegrationEventHandler<UserRegisteredPayload> {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredIntegrationEventHandler.class);

    private final ICommandBus commandBus;

    public UserRegisteredIntegrationEventHandler(ICommandBus commandBus) {
        this.commandBus = commandBus;
    }

    @Override
    public String eventType() {
        return UserRegisteredIntegrationEvent.EVENT_TYPE;
    }

    @Override
    public void handle(UserRegisteredPayload payload) {

        if (payload == null) {
            throw new IllegalArgumentException("Payload is null");
        }

        UUID userId;
        try {
            userId = UUID.fromString(payload.getUserId());
        } catch (Exception e) {
            throw new IllegalStateException("Invalid userId: " + payload.getUserId());
        }

        String tenantId = payload.getTenantId();

        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalStateException("Invalid tenantId");
        }

        log.info("Dispatching InitializeUserPermissionsCommand for user={}, tenant={}", userId, tenantId);

        Result<InitializeUserPermissionsResult> result = commandBus
                .send(new InitializeUserPermissionsCommand(
                        new InitializeUserPermissionsRequest(userId, tenantId)))
                .join();

        if (!result.isSuccessful()) {
            throw new IllegalStateException(
                    "InitializeUserPermissions failed: " + result.getMessageWithErrors());
        }
    }
}
