package com.notification_service.controller;

import com.notification_service.dto.UserNotificationDto;
import com.notification_service.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendNotification(@RequestBody UserNotificationDto notification) {
        emailService.sendNotification(notification);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Уведомление успешно отправлено");
        response.put("email", notification.getEmail());
        response.put("operation", notification.getOperation());

        return ResponseEntity.ok(response);
    }
}
