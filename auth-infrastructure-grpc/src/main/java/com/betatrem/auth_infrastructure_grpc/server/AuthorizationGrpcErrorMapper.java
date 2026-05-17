package com.betatrem.auth_infrastructure_grpc.server;

import com.betatrem.shared_kernel_application.common.models.results.Result;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.stereotype.Component;

/**
 * Standard mapper for Auth gRPC services.
 * Decouples transport-specific error logic from business service implementations.
 * Following pattern from IdentityGrpcErrorMapper.
 */
@Component
public class AuthorizationGrpcErrorMapper {

    public StatusRuntimeException mapFailure(Result<?> result) {
        if (result == null) {
            return Status.INTERNAL.withDescription("NULL_RESULT: Result object is missing").asRuntimeException();
        }

        String code = result.getErrors().isEmpty() ? "INTERNAL_ERROR" : result.getErrors().get(0).getCode();
        String msg = result.getMessage() != null ? result.getMessage() : "Authorization operation failed";

        Status status = switch (code) {
            case "VALIDATION_ERROR" -> Status.INVALID_ARGUMENT;
            case "UNAUTHORIZED" -> Status.UNAUTHENTICATED;
            case "FORBIDDEN" -> Status.PERMISSION_DENIED;
            case "NOT_FOUND" -> Status.NOT_FOUND;
            case "CONFLICT" -> Status.ABORTED;
            default -> Status.INTERNAL;
        };

        return status.withDescription(code + ": " + msg).asRuntimeException();
    }
}
