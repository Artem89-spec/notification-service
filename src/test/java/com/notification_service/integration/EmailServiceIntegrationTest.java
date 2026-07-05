package com.notification_service.integration;

import com.notification_service.dto.UserNotificationDto;
import com.notification_service.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class EmailServiceIntegrationTest {

    @MockBean
    private JavaMailSender mailSender;

    @Autowired
    private EmailService emailService;

    @Test
    void shouldSendEmailForCreateOperation() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        UserNotificationDto notification = new UserNotificationDto();
        notification.setEmail("test@example.com");
        notification.setOperation("CREATE");

        emailService.sendNotification(notification);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldSendEmailForDeleteOperation() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        UserNotificationDto notification = new UserNotificationDto();
        notification.setEmail("test@example.com");
        notification.setOperation("DELETE");

        emailService.sendNotification(notification);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldSendEmailWithCorrectContentForCreate() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        UserNotificationDto notification = new UserNotificationDto();
        notification.setEmail("test@example.com");
        notification.setOperation("CREATE");

        emailService.sendNotification(notification);

        verify(mailSender).send(argThat((SimpleMailMessage msg) ->
                msg.getTo()[0].equals("test@example.com") &&
                        msg.getSubject().equals("Аккаунт создан") &&
                        msg.getText().contains("Здравствуйте! Ваш аккаунт на сайте")
        ));
    }

    @Test
    void shouldSendEmailWithCorrectContentForDelete() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        UserNotificationDto notification = new UserNotificationDto();
        notification.setEmail("test@example.com");
        notification.setOperation("DELETE");

        emailService.sendNotification(notification);

        verify(mailSender).send(argThat((SimpleMailMessage msg) ->
                msg.getTo()[0].equals("test@example.com") &&
                        msg.getSubject().equals("Аккаунт удалён") &&
                        msg.getText().contains("Здравствуйте! Ваш аккаунт был удалён")
        ));
    }
}

