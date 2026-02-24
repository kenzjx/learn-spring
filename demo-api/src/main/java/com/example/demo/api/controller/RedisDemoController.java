package com.example.demo.api.controller;

import com.example.demo.infrastructure.redis.RedisDemoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Demo Redis – GET/POST key-value (dự án demo dùng Redis).
 * Cần chạy Redis: docker compose up -d (redis).
 */
@RestController
@RequestMapping("/api/v1/demo/redis")
@Tag(name = "Redis Demo", description = "Lưu/lấy giá trị qua Redis")
public class RedisDemoController {

    private final RedisDemoService redisDemoService;

    public RedisDemoController(RedisDemoService redisDemoService) {
        this.redisDemoService = redisDemoService;
    }

    @GetMapping("/{key}")
    @Operation(summary = "Lấy giá trị theo key")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String key) {
        return redisDemoService.get(key)
                .map(value -> ResponseEntity.ok(Map.of("key", key, "value", value)))
                .orElse(ResponseEntity.ok(Map.of("key", key, "value", (Object) null)));
    }

    @PostMapping
    @Operation(summary = "Lưu key-value (TTL 1h)")
    public ResponseEntity<Map<String, String>> set(@RequestParam String key, @RequestParam String value) {
        redisDemoService.set(key, value);
        return ResponseEntity.ok(Map.of("key", key, "value", value, "status", "saved"));
    }

    @DeleteMapping("/{key}")
    @Operation(summary = "Xóa key")
    public ResponseEntity<Map<String, String>> delete(@PathVariable String key) {
        redisDemoService.delete(key);
        return ResponseEntity.ok(Map.of("key", key, "status", "deleted"));
    }
}
