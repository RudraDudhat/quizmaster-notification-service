package com.quizmaster.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Email alert delivery. Stubbed for now — logs what would be sent. Swap the
 * body for a real provider (Spring Mail / SES / SendGrid) without touching
 * callers.
 */
@Component
@Slf4j
public class EmailSender {

    public void send(String toEmail, String subject, String body) {
        if (toEmail == null || toEmail.isBlank()) {
            return;
        }
        // TODO: integrate a real mail provider.
        log.info("[EMAIL] to={} subject=\"{}\"", toEmail, subject);
    }
}
