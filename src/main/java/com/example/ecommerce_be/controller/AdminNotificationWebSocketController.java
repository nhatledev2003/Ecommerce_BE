package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.Notification;
import com.example.ecommerce_be.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Controller
public class AdminNotificationWebSocketController {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/admin-send-notification")
    public void sendNotification(Map<String, String> payload) {
        Long userId = Long.parseLong(payload.get("userId"));
        String title = payload.get("title");
        String content = payload.get("content");

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setStatus(Notification.Status.UNREAD);
        notificationRepository.save(notification);

        Map<String, Object> response = new HashMap<>();
        response.put("id", notification.getId());
        response.put("title", title);
        response.put("content", content);
        response.put("sentAt", notification.getSentAt().toString());
        response.put("status", "UNREAD");
        
        System.out.println("Sending notification to user: " + response);
        messagingTemplate.convertAndSend(
                "/user/" + userId + "/queue/notifications",
                response
        );
    }
}