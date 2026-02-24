package com.example.demo.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Kết quả phân trang chuẩn – dùng cho API trả về list có page/size/total.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PagedResult<T>(
        List<T> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static <T> PagedResult<T> of(List<T> content, int number, int size, long totalElements) {
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        return new PagedResult<>(
                content,
                number,
                size,
                totalElements,
                totalPages,
                number == 0,
                number >= totalPages - 1
        );
    }
}
