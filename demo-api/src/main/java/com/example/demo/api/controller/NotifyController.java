package com.example.demo.api.controller;

import com.example.demo.infrastructure.websocket.NotifyHub;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notify")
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
