package com.notification_service.integration;

import com.notification_service.NotificationServiceApplication;
import com.notification_service.dto.UserNotificationDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@SpringBootTest(classes = NotificationServiceApplication.class)
@Testcontainers
class NotificationServiceIntegrationTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("apache/kafka:latest")  // ← Официальный образ
    );

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("app.kafka.topic.user-events", () -> "user-events");

        registry.add("spring.kafka.producer.key-serializer",
                () -> "org.apache.kafka.common.serialization.StringSerializer");
        registry.add("spring.kafka.producer.value-serializer",
                () -> "org.springframework.kafka.support.serializer.JsonSerializer");

        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> "25");
        registry.add("spring.mail.username", () -> "test");
        registry.add("spring.mail.password", () -> "test");
    }

    @MockBean
    private JavaMailSender mailSender;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    void shouldSendEmailWhenUserCreated() throws Exception {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        UserNotificationDto notification = new UserNotificationDto();
        notification.setEmail("test@example.com");
        notification.setOperation("CREATE");

        kafkaTemplate.send("user-events", notification);

        verify(mailSender, timeout(5000).times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldSendEmailWhenUserDeleted() throws Exception {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        UserNotificationDto notification = new UserNotificationDto();
        notification.setEmail("test@example.com");
        notification.setOperation("DELETE");
        notification.setUserId(1L);
        notification.setUserName("Test User");

        kafkaTemplate.send("user-events", notification);

        verify(mailSender, timeout(5000).times(1)).send(any(SimpleMailMessage.class));
    }
}

