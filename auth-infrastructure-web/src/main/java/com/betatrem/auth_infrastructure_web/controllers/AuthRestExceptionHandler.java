package com.betatrem.auth_infrastructure_web.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.betatrem.shared_kernel_application.common.exceptions.ValidationException;
import com.betatrem.shared_kernel_application.common.models.results.Result;

@RestControllerAdvice
public class AuthRestExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Result<Object>> handleValidation(ValidationException exception) {
        String message = exception.getErrors() == null || exception.getErrors().isEmpty()
                ? "Validation failed"
                : exception.getErrors().get(0).getMessage();
        return ResponseEntity.badRequest().body(Result.failure(message, "VALIDATION_ERROR"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Object>> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Result.failure(exception.getMessage(), "VALIDATION_ERROR"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Object>> handleUnhandled(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.failure(exception.getMessage(), "INTERNAL_ERROR"));
    }
}
