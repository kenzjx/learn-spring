package com.example.demo.config;

import com.example.demo.dto.ApiError;
import com.example.demo.dto.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * Bọc mọi response thành công theo convention ApiResponse (success, data, message).
 * Giống middleware format response bên ASP.NET Core.
 */
@RestControllerAdvice(basePackages = "com.example.demo.controller")
public class ApiResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        Class<?> type = returnType.getParameterType();
        return type != ApiResponse.class && type != ApiError.class;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        // void / 204 No Content: không body, không wrap
        if (body == null) {
            return null;
        }
        // Đã là ApiResponse thì giữ nguyên (ví dụ từ exception handler trả ApiError)
        if (body instanceof ApiResponse<?> || body instanceof ApiError) {
            return body;
        }
        return ApiResponse.ok(body);
    }
}
