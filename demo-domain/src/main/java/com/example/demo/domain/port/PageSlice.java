package com.example.demo.domain.port;

import java.util.List;

/**
 * Kết quả slice từ repository (content + totalElements) – dùng cho phân trang.
 */
public record PageSlice<T>(List<T> content, long totalElements) {}
