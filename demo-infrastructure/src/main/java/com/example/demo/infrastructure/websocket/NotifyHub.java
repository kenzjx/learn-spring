package com.example.demo.infrastructure.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class NotifyHub {

    private final SimpMessagingTemplate messagingTemplate;

    public NotifyHub(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/notify")
    @SendTo("/topic/notifications")
    public String broadcast(String message) {
        return "[" + java.time.Instant.now() + "] " + message;
    }

    public void sendToAll(String payload) {
        messagingTemplate.convertAndSend("/topic/notifications", payload);
    }
}
