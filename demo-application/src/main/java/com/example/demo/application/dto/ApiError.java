package com.example.demo.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        boolean success,
        String message,
        String code,
        int status,
        Instant timestamp,
        List<FieldError> errors
) {
    public static ApiError of(int status, String code, String message) {
        return new ApiError(false, message, code, status, Instant.now(), null);
    }

    public static ApiError of(int status, String code, String message, List<FieldError> errors) {
        return new ApiError(false, message, code, status, Instant.now(), errors);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record FieldError(String field, String message) {}
}
