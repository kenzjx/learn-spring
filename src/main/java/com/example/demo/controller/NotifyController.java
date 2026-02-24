package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;

/**
 * REST endpoint để test WebSocket broadcast (gọi từ Swagger/curl).
 */
@RestController
@RequestMapping("/api/notify")
public class NotifyController {

    private final NotifyHub notifyHub;

    public NotifyController(NotifyHub notifyHub) {
        this.notifyHub = notifyHub;
    }

    @PostMapping
    public String send(@RequestBody(required = false) String message) {
        String payload = message != null ? message : "Hello from server";
        notifyHub.sendToAll(payload);
        return "Đã gửi: " + payload;
    }
}
