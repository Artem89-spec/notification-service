package com.notification_service.service;

import com.notification_service.dto.UserNotificationDto;
import com.notification_service.exception.EmailSendingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.site-name}")
    private String siteName;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNotification(UserNotificationDto notification) {
        try {
            String subject = getSubject(notification.getOperation());
            String text = getMessageText(notification);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(notification.getEmail());
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            logger.info("Email отправлен на {} с темой '{}'", notification.getEmail(), subject);

        } catch (Exception e) {
            logger.error("Ошибка при отправке email на {}: {}", notification.getEmail(), e.getMessage());
            throw new EmailSendingException(notification.getEmail(), e.getMessage());
        }
    }

    private String getSubject(String operation) {
        if ("CREATE".equalsIgnoreCase(operation)) {
            return "Аккаунт создан";
        } else if ("DELETE".equalsIgnoreCase(operation)) {
            return "Аккаунт удалён";
        }
        return "Уведомление";
    }

    private String getMessageText(UserNotificationDto notification) {
        if ("CREATE".equalsIgnoreCase(notification.getOperation())) {
            return String.format("Здравствуйте! Ваш аккаунт на сайте %s был успешно создан.", siteName);
        } else if ("DELETE".equalsIgnoreCase(notification.getOperation())) {
            return "Здравствуйте! Ваш аккаунт был удалён.";
        }
        return "Уведомление от " + siteName;
    }
}
