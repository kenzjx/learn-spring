package com.example.demo.api.config;

import com.example.demo.application.dto.ApiError;
import com.example.demo.application.dto.ApiResponse;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * Bọc response thành công thành ApiResponse + ghi metric (tự động đếm API success).
 */
@RestControllerAdvice(basePackages = "com.example.demo.api.controller")
public class ApiResponseAdvice implements ResponseBodyAdvice<Object> {

    private final MeterRegistry meterRegistry;

    public ApiResponseAdvice(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        Class<?> type = returnType.getParameterType();
        return type != ApiResponse.class && type != ApiError.class;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body == null) return null;
        if (body instanceof ApiError) return body;
        // Metric: mọi response đi qua đây là thành công (controller return bình thường hoặc ApiResponse)
        String method = request.getMethod() != null ? request.getMethod().name() : "UNKNOWN";
        meterRegistry.counter("api_requests_total", "outcome", "success", "method", method).increment();
        if (body instanceof ApiResponse<?>) return body;
        return ApiResponse.ok(body);
    }
}
