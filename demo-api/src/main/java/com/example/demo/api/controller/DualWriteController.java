package com.example.demo.api.controller;

import com.example.demo.application.dto.ApiResponse;
import com.example.demo.application.dto.EmployeeCreateRequest;
import com.example.demo.application.usecase.EmployeeUseCase;
import com.example.demo.domain.model.Employee;
import com.example.demo.infrastructure.persistence.mongodb.AuditLogDocument;
import com.example.demo.infrastructure.persistence.mongodb.AuditLogService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Demo dual-write: Oracle (SQL) + MongoDB (NoSQL).
 * POST tạo Employee trong Oracle (JPA) và ghi audit log tương ứng vào MongoDB.
 */
@RestController
@RequestMapping("/api/v1/demo")
public class DualWriteController {

    private final EmployeeUseCase employeeUseCase;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public DualWriteController(EmployeeUseCase employeeUseCase,
                               AuditLogService auditLogService,
                               ObjectMapper objectMapper) {
        this.employeeUseCase = employeeUseCase;
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    /**
     * Tạo Employee (Oracle/SQL) và ghi audit log (MongoDB/NoSQL) trong một request.
     */
    @PostMapping("/dual-write")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Map<String, Object>> dualWrite(@Valid @RequestBody EmployeeCreateRequest request)
            throws JsonProcessingException {
        // 1. Oracle (SQL): tạo Employee
        Employee employee = new Employee(request.name, request.email);
        employee = employeeUseCase.create(employee);

        // 2. MongoDB (NoSQL): ghi audit log
        String payload = objectMapper.writeValueAsString(
                Map.of("name", employee.getName(), "email", employee.getEmail(), "id", employee.getId()));
        AuditLogDocument audit = auditLogService.save(
                "Employee",
                String.valueOf(employee.getId()),
                "CREATE",
                payload
        );

        return ApiResponse.ok(Map.of(
                "oracle", Map.of("id", employee.getId(), "name", employee.getName(), "email", employee.getEmail()),
                "mongodb", Map.of("auditId", audit.getId(), "entityType", audit.getEntityType(), "action", audit.getAction())
        ), "Employee lưu Oracle, audit log lưu MongoDB");
    }
}
