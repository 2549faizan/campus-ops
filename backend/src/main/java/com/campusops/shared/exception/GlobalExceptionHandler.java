package com.campusops.shared.exception;

import com.campusops.shared.response.ErrorResponse;
import com.campusops.shared.response.ValidationErrorResponse;
import com.campusops.shared.tracing.TraceContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        List<ValidationErrorResponse> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ValidationErrorResponse(error.getField(), error.getDefaultMessage()))
                .toList();

        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.validation("Validation failed", errors, TraceContext.getTraceId()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException exception) {
        return build(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler(TenantAccessDeniedException.class)
    ResponseEntity<ErrorResponse> handleTenantAccessDenied(TenantAccessDeniedException exception) {
        return build(HttpStatus.FORBIDDEN, exception);
    }

    @ExceptionHandler(WorkflowException.class)
    ResponseEntity<ErrorResponse> handleWorkflow(WorkflowException exception) {
        return build(HttpStatus.CONFLICT, exception);
    }

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ErrorResponse> handleBusiness(BusinessException exception) {
        return build(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException exception) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of(ErrorCode.UNAUTHORIZED.name(), "Authentication required", TraceContext.getTraceId()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException exception) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.of(ErrorCode.FORBIDDEN.name(), "Access denied", TraceContext.getTraceId()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(ErrorCode.INTERNAL_ERROR.name(), "Unexpected server error", TraceContext.getTraceId()));
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, BusinessException exception) {
        return ResponseEntity
                .status(status)
                .body(ErrorResponse.of(exception.getErrorCode().name(), exception.getMessage(), TraceContext.getTraceId()));
    }
}
