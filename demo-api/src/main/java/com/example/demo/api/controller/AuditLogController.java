package com.example.demo.api.controller;

import com.example.demo.application.dto.ApiResponse;
import com.example.demo.infrastructure.persistence.mongodb.AuditLogDocument;
import com.example.demo.infrastructure.persistence.mongodb.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API đọc/ghi audit log từ MongoDB (NoSQL). Oracle dùng cho Employee/Department.
 */
@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ApiResponse<Page<AuditLogDocument>> list(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ApiResponse.ok(auditLogService.findAll(pageable));
    }

    @GetMapping("/latest")
    public ApiResponse<List<AuditLogDocument>> latest(@RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(auditLogService.findLatest(size));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuditLogDocument> create(@RequestBody Map<String, String> body) {
        String entityType = body.getOrDefault("entityType", "DEMO");
        String entityId = body.getOrDefault("entityId", null);
        String action = body.getOrDefault("action", "CREATE");
        String payload = body.getOrDefault("payload", "{}");
        AuditLogDocument doc = auditLogService.save(entityType, entityId, action, payload);
        return ApiResponse.ok(doc, "Đã ghi audit log vào MongoDB");
    }
}
