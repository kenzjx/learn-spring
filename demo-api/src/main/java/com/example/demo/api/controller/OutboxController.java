package com.example.demo.api.controller;

import com.example.demo.application.dto.ApiResponse;
import com.example.demo.infrastructure.outbox.OutboxService;
import com.example.demo.infrastructure.persistence.entity.OutboxEventEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Demo Outbox pattern: ghi event vào bảng OUTBOX_EVENT (PENDING).
 * Quartz job OutboxPublisherJob sẽ đọc và publish lên Kafka topic "outbox-events".
 */
@RestController
@RequestMapping("/api/v1/outbox")
public class OutboxController {

    private final OutboxService outboxService;

    public OutboxController(OutboxService outboxService) {
        this.outboxService = outboxService;
    }

    @PostMapping("/demo")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Long> appendDemo(@RequestBody(required = false) String payload) {
        String body = payload != null ? payload : "{\"message\":\"hello outbox\"}";
        OutboxEventEntity e = outboxService.append("DEMO", null, "DemoEvent", body);
        return ApiResponse.ok(e.getId(), "Event đã ghi vào outbox (PENDING). Quartz sẽ publish lên Kafka.");
    }
}
