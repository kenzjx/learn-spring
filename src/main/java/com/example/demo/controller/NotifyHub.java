package com.example.demo.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * "Hub" kiểu SignalR: nhận message từ client, broadcast hoặc gửi cho topic.
 */
@Controller
public class NotifyHub {

    private final SimpMessagingTemplate messagingTemplate;

    public NotifyHub(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Client gửi đến /app/notify → broadcast cho tất cả subscribe /topic/notifications.
     * Giống Hub: Clients.All.SendAsync("ReceiveMessage", message);
     */
    @MessageMapping("/notify")
    @SendTo("/topic/notifications")
    public String broadcast(String message) {
        return "[" + java.time.Instant.now() + "] " + message;
    }

    /**
     * Gửi từ code bất kỳ (service, scheduler...) tới mọi client đang subscribe /topic/notifications.
     * Giống: await Clients.All.SendAsync("Notify", payload);
     */
    public void sendToAll(String payload) {
        messagingTemplate.convertAndSend("/topic/notifications", payload);
    }
}
