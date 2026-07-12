package com.notification_service.service;

import com.notification_service.dto.UserNotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    private final EmailService emailService;

    public KafkaConsumerService(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "${app.kafka.topic.user-events}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void consumeUserEvent(UserNotificationDto notification) {
        logger.info("Получено сообщение из Kafka: {}", notification);

        try {
            emailService.sendNotification(notification);
            logger.info("Уведомление успешно отправлено на email: {}", notification.getEmail());
        } catch (Exception e) {
            logger.error("Ошибка при обработке сообщения из Kafka: {}", e.getMessage());
        }
    }
}
