package com.betatrem.auth_infrastructure_grpc.services;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.betatrem.auth_application.decision.decide_permission.DecidePermissionQuery;
import com.betatrem.auth_application.decision.decide_permission.DecidePermissionRequest;
import com.betatrem.auth_application.query.check_permission.CheckPermissionQuery;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileQuery;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileRequest;
import com.betatrem.auth_application.query.get_authorization_profile.GetAuthorizationProfileResult;
import com.betatrem.auth_contract.grpc.CheckPermissionRequest;
import com.betatrem.auth_contract.grpc.CheckPermissionResponse;
import com.betatrem.auth_contract.grpc.CheckPermissionsRequest;
import com.betatrem.auth_contract.grpc.CheckPermissionsResponse;
import com.betatrem.auth_contract.grpc.DecidePermissionRequestOrBuilder;
import com.betatrem.auth_contract.grpc.DecidePermissionResponse;
import com.betatrem.auth_contract.grpc.GetProfileRequest;
import com.betatrem.auth_contract.grpc.GetProfileResponse;
import com.betatrem.auth_contract.grpc.SystemRole;
import com.betatrem.auth_contract.grpc.AuthorizationServiceGrpc.AuthorizationServiceImplBase;
import com.betatrem.shared_kernel_application.common.interfaces.bus.IQueryBus;
import com.betatrem.auth_infrastructure_grpc.server.AuthorizationGrpcErrorMapper;
import com.google.protobuf.Struct;
import com.google.protobuf.Value;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

/**
 * Transport adapter: gRPC -> application query bus.
 *
 * Note: ExecutionContext (userId/tenantId) is propagated via gRPC metadata by
 * ContextPropagationServerInterceptor (platform).
 */
public final class AuthorizationGrpcService extends AuthorizationServiceImplBase {

    private final IQueryBus queryBus;
    private final AuthorizationGrpcErrorMapper errorMapper;

    public AuthorizationGrpcService(IQueryBus queryBus, AuthorizationGrpcErrorMapper errorMapper) {
        this.queryBus = queryBus;
        this.errorMapper = errorMapper;
    }

    @Override
    public void checkPermission(CheckPermissionRequest request,
            StreamObserver<CheckPermissionResponse> responseObserver) {
        String code = request != null ? request.getPermissionCode() : null;
        queryBus.send(new CheckPermissionQuery(new com.betatrem.auth_application.query.check_permission.CheckPermissionRequest(code)))
                .whenComplete((rm, err) -> {
                    if (err != null) {
                        responseObserver.onError(err);
                        return;
                    }
                    if (rm == null) {
                        responseObserver.onError(Status.INTERNAL.withDescription("Null Result").asRuntimeException());
                        return;
                    }
                    if (rm.isFailed()) {
                        responseObserver.onError(errorMapper.mapFailure(rm));
                        return;
                    }
                    boolean allowed = rm.getData() != null && rm.getData().allowed();
                    responseObserver.onNext(CheckPermissionResponse.newBuilder().setAllowed(allowed).build());
                    responseObserver.onCompleted();
                });
    }

    @Override
    public void checkPermissions(CheckPermissionsRequest request,
            StreamObserver<CheckPermissionsResponse> responseObserver) {
        // Minimal implementation: call checkPermission for each code sequentially.
        // If you want max performance, we should add a batch query port + handler.
        var builder = CheckPermissionsResponse.newBuilder();
        if (request == null || request.getPermissionCodesCount() == 0) {
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
            return;
        }

        // Simple sequential chaining to keep code compact.
        CompletableFuture<Void> chain = CompletableFuture.completedFuture(null);
        for (String code : request.getPermissionCodesList()) {
            chain = chain.thenCompose(ignored -> queryBus.send(new CheckPermissionQuery(new com.betatrem.auth_application.query.check_permission.CheckPermissionRequest(code)))
                    .thenAccept(rm -> {
                        if (rm == null || rm.isFailed()) {
                            builder.putResults(code, false);
                        } else {
                            builder.putResults(code, rm.getData() != null && rm.getData().allowed());
                        }
                    }));
        }

        chain.whenComplete((ignored, err) -> {
            if (err != null) {
                responseObserver.onError(err);
                return;
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        });
    }

    @Override
    public void decidePermission(
            com.betatrem.auth_contract.grpc.DecidePermissionRequest request,
            StreamObserver<DecidePermissionResponse> responseObserver) {
        queryBus.send(new DecidePermissionQuery(new DecidePermissionRequest(
                        blankToNull(request.getUserId()),
                        blankToNull(request.getTenantId()),
                        blankToNull(request.getAction()),
                        toJavaMap(request))))
                .whenComplete((rm, err) -> {
                    if (err != null) {
                        responseObserver.onError(err);
                        return;
                    }
                    if (rm == null) {
                        responseObserver.onError(Status.INTERNAL.withDescription("Null Result").asRuntimeException());
                        return;
                    }
                    if (rm.isFailed()) {
                        responseObserver.onError(errorMapper.mapFailure(rm));
                        return;
                    }

                    var data = rm.getData();
                    responseObserver.onNext(DecidePermissionResponse.newBuilder()
                            .setAllowed(data != null && data.allowed())
                            .setReason(data != null && data.reason() != null ? data.reason() : "")
                            .build());
                    responseObserver.onCompleted();
                });
    }

    @Override
    public void getProfile(GetProfileRequest request, StreamObserver<GetProfileResponse> responseObserver) {
        String userId = request != null ? request.getUserId() : null;
        String tenantId = request != null ? request.getTenantId() : null;

        queryBus.send(new GetAuthorizationProfileQuery(new GetAuthorizationProfileRequest(userId, tenantId)))
                .whenComplete((rm, err) -> {
                    if (err != null) {
                        responseObserver.onError(err);
                        return;
                    }
                    if (rm == null) {
                        responseObserver.onError(Status.INTERNAL.withDescription("Null Result").asRuntimeException());
                        return;
                    }
                    if (rm.isFailed()) {
                        responseObserver.onError(errorMapper.mapFailure(rm));
                        return;
                    }

                    GetAuthorizationProfileResult m = rm.getData();
                    GetProfileResponse.Builder b = GetProfileResponse.newBuilder();
                    if (m != null) {
                        b.setUserId(nz(m.userId()));
                        b.setTenantId(nz(m.tenantId()));
                        if (m.roles() != null) {
                            m.roles().stream()
                                    .map(this::toGrpcRole)
                                    .forEach(b::addRoles);
                        }
                        if (m.permissions() != null) {
                            b.addAllPermissions(m.permissions());
                        }
                        if (m.claims() != null) {
                            b.putAllClaims(m.claims());
                        }
                        b.setProfileVersion(m.version());
                    }
                    responseObserver.onNext(b.build());
                    responseObserver.onCompleted();
                });
    }

    private String nz(String s) {
        return s == null ? "" : s;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private Map<String, Object> toJavaMap(DecidePermissionRequestOrBuilder request) {
        if (request == null || !request.hasResourceContext()) {
            return Map.of();
        }
        return structToMap(request.getResourceContext());
    }

    private Map<String, Object> structToMap(Struct struct) {
        Map<String, Object> resource = new LinkedHashMap<>();
        struct.getFieldsMap().forEach((key, value) -> resource.put(key, valueToJava(value)));
        return resource;
    }

    private Object valueToJava(Value value) {
        return switch (value.getKindCase()) {
            case STRING_VALUE -> value.getStringValue();
            case NUMBER_VALUE -> value.getNumberValue();
            case BOOL_VALUE -> value.getBoolValue();
            case STRUCT_VALUE -> structToMap(value.getStructValue());
            case LIST_VALUE -> value.getListValue().getValuesList().stream().map(this::valueToJava).toList();
            case NULL_VALUE, KIND_NOT_SET -> null;
        };
    }

    private SystemRole toGrpcRole(com.betatrem.auth_domain.model.enums.SystemRole role) {
        if (role == null) {
            return SystemRole.SYSTEM_ROLE_UNSPECIFIED;
        }
        return switch (role) {
            case ADMIN -> SystemRole.SYSTEM_ROLE_ADMIN;
            case USER -> SystemRole.SYSTEM_ROLE_USER;
            case SELLER -> SystemRole.SYSTEM_ROLE_SELLER;
        };
    }
}
