package com.betatrem.auth_infrastructure_web.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.betatrem.shared_kernel_application.common.models.results.Result;

final class RestResultMapper {
    private RestResultMapper() {
    }

    static <T> ResponseEntity<Result<T>> map(Result<T> result, HttpStatus success) {
        if (result == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.failure("Null result", "INTERNAL_ERROR"));
        }
        if (result.isSuccessful()) {
            return ResponseEntity.status(success).body(result);
        }

        String code = result.getErrors().isEmpty() ? "INTERNAL_ERROR" : result.getErrors().get(0).getCode();
        HttpStatus status = switch (code) {
            case "VALIDATION_ERROR", "BUSINESS_RULE_VIOLATION" -> HttpStatus.BAD_REQUEST;
            case "UNAUTHORIZED" -> HttpStatus.UNAUTHORIZED;
            case "FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "CONFLICT" -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        return ResponseEntity.status(status).body(result);
    }
}
