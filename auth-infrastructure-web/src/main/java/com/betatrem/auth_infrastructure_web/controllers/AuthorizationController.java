package com.betatrem.auth_infrastructure_web.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betatrem.auth_application.decision.decide_permission.DecidePermissionQuery;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionRequest;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionResult;
import com.betatrem.auth_application.query.check_permission.CheckPermissionQuery;
import com.betatrem.auth_application.query.check_permission.CheckPermissionRequest;
import com.betatrem.auth_application.query.check_permission.CheckPermissionResult;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileQuery;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileRequest;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileResult;
import com.betatrem.auth_infrastructure_web.controllers.dto.CheckPermissionHttpRequest;
import com.betatrem.auth_infrastructure_web.controllers.dto.DecidePermissionHttpRequest;
import com.betatrem.shared_kernel_application.common.interfaces.bus.IQueryBus;
import com.betatrem.shared_kernel_application.common.models.results.Result;

@RestController
@RequestMapping("/api/v1/authz")
public class AuthorizationController {

    private final IQueryBus queryBus;

    public AuthorizationController(IQueryBus queryBus) {
        this.queryBus = queryBus;
    }

    @GetMapping("/me/profile")
    public ResponseEntity<Result<GetAuthorizationProfileResult>> getMyAuthorizationProfile() {
        Result<GetAuthorizationProfileResult> result = queryBus.send(
                new GetAuthorizationProfileQuery(new GetAuthorizationProfileRequest(null, null))).join();
        return RestResultMapper.map(result, HttpStatus.OK);
    }

    @PostMapping("/decide")
    public ResponseEntity<Result<DecidePermissionResult>> decidePermission(
            @RequestBody DecidePermissionHttpRequest request) {
        Result<DecidePermissionResult> result = queryBus.send(new DecidePermissionQuery(
                new DecidePermissionRequest(
                        request.userId(),
                        request.tenantId(),
                        request.action(),
                        request.resource())))
                .join();
        return RestResultMapper.map(result, HttpStatus.OK);
    }

    @PostMapping("/me/check")
    public ResponseEntity<Result<CheckPermissionResult>> checkPermission(
            @RequestBody CheckPermissionHttpRequest request) {
        Result<CheckPermissionResult> result = queryBus.send(
                new CheckPermissionQuery(
                        new CheckPermissionRequest(
                                request.permissionCode())))
                .join();
        return RestResultMapper.map(result, HttpStatus.OK);
    }
}
