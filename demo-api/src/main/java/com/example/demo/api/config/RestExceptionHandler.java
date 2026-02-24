package com.example.demo.api.config;

import com.example.demo.application.dto.ApiError;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Xử lý exception → ApiError + ghi metric (tự động đếm API lỗi theo status/code).
 */
@RestControllerAdvice
public class RestExceptionHandler {

    private final MeterRegistry meterRegistry;

    public RestExceptionHandler(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    private void recordError(int status, String code) {
        meterRegistry.counter("api_requests_total",
                "outcome", "error",
                "status", String.valueOf(status),
                "code", code != null ? code : "UNKNOWN").increment();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        List<ApiError.FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiError.FieldError(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());
        ApiError body = ApiError.of(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                "Dữ liệu không hợp lệ",
                errors
        );
        recordError(HttpStatus.BAD_REQUEST.value(), "VALIDATION_ERROR");
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Tham số không đúng kiểu: " + ex.getName();
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST.value(), "BAD_REQUEST", message);
        recordError(HttpStatus.BAD_REQUEST.value(), "BAD_REQUEST");
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex) {
        String message = "Thiếu tham số bắt buộc: " + ex.getParameterName();
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST.value(), "BAD_REQUEST", message);
        recordError(HttpStatus.BAD_REQUEST.value(), "BAD_REQUEST");
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex) {
        ApiError body = ApiError.of(HttpStatus.UNAUTHORIZED.value(), "UNAUTHORIZED", "Sai tên đăng nhập hoặc mật khẩu");
        recordError(HttpStatus.UNAUTHORIZED.value(), "UNAUTHORIZED");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST.value(), "BAD_REQUEST", ex.getMessage());
        recordError(HttpStatus.BAD_REQUEST.value(), "BAD_REQUEST");
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> handleRuntime(RuntimeException ex) {
        String msg = ex.getMessage();
        int status = HttpStatus.INTERNAL_SERVER_ERROR.value();
        String code = "INTERNAL_ERROR";
        if (msg != null) {
            if (msg.contains("not found") || msg.contains("Not found")) {
                status = HttpStatus.NOT_FOUND.value();
                code = "NOT_FOUND";
            } else if (msg.contains("already exists") || msg.contains("Already exists")) {
                status = HttpStatus.CONFLICT.value();
                code = "CONFLICT";
            }
        }
        ApiError body = ApiError.of(status, code, msg != null ? msg : "Lỗi không xác định");
        recordError(status, code);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAny(Exception ex) {
        int status = HttpStatus.INTERNAL_SERVER_ERROR.value();
        String code = "INTERNAL_ERROR";
        ApiError body = ApiError.of(
                status,
                code,
                ex.getMessage() != null ? ex.getMessage() : "Lỗi hệ thống"
        );
        recordError(status, code);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
