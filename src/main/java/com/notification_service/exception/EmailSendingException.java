package com.notification_service.exception;

public class EmailSendingException extends RuntimeException {
    private final String email;

    public EmailSendingException(String email, String message) {
        super(String.format("Ошибка отправки email на %s: %s", email, message));
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
