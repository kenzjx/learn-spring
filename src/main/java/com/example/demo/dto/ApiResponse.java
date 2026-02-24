package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Convention chung cho mọi response thành công.
 * Giống format chuẩn bên ASP.NET Core (success, data, message).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        T data,
        String message
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, message);
    }
}
