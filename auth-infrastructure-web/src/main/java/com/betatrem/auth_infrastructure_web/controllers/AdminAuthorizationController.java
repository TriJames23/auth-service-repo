package com.betatrem.auth_infrastructure_web.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserCommand;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserRequest;
import com.betatrem.auth_application.command.assign_role_to_user.AssignRoleToUserResult;
import com.betatrem.auth_application.command.create_role.CreateRoleCommand;
import com.betatrem.auth_application.command.create_role.CreateRoleRequest;
import com.betatrem.auth_application.command.create_role.CreateRoleResult;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleCommand;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleRequest;
import com.betatrem.auth_application.command.grant_permission_to_role.GrantPermissionToRoleResult;
import com.betatrem.auth_infrastructure_web.controllers.dto.AssignRoleToUserHttpRequest;
import com.betatrem.auth_infrastructure_web.controllers.dto.CreateRoleHttpRequest;
import com.betatrem.auth_infrastructure_web.controllers.dto.GrantPermissionToRoleHttpRequest;
import com.betatrem.shared_kernel_application.common.interfaces.bus.ICommandBus;
import com.betatrem.shared_kernel_application.common.models.results.Result;

@RestController
@RequestMapping("/api/v1/authz/admin")
public class AdminAuthorizationController {

    private final ICommandBus commandBus;

    public AdminAuthorizationController(ICommandBus commandBus) {
        this.commandBus = commandBus;
    }

    @PostMapping("/roles")
    public ResponseEntity<Result<CreateRoleResult>> createRole(
            @RequestBody CreateRoleHttpRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        Result<CreateRoleResult> result = commandBus.send(
                new CreateRoleCommand(new CreateRoleRequest(request.name(), request.description()))).join();
        return RestResultMapper.map(result, HttpStatus.CREATED);
    }

    @PostMapping("/roles/{roleId}/permissions")
    public ResponseEntity<Result<GrantPermissionToRoleResult>> grantPermissionToRole(
            @PathVariable("roleId") UUID roleId,
            @RequestBody GrantPermissionToRoleHttpRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        Result<GrantPermissionToRoleResult> result = commandBus.send(
                new GrantPermissionToRoleCommand(new GrantPermissionToRoleRequest(roleId, request.permissionCode())))
                .join();
        return RestResultMapper.map(result, HttpStatus.OK);
    }

    @PostMapping("/user-roles")
    public ResponseEntity<Result<AssignRoleToUserResult>> assignRoleToUser(
            @RequestBody AssignRoleToUserHttpRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        Result<AssignRoleToUserResult> result = commandBus.send(
                new AssignRoleToUserCommand(
                        new AssignRoleToUserRequest(request.userId(), request.tenantId(), request.role())))
                .join();
        return RestResultMapper.map(result, HttpStatus.OK);
    }
}
