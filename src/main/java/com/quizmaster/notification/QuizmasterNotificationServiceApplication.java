package com.quizmaster.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Notification-service — consumes grading events off Kafka and turns them into
 * in-app notifications (persisted) and email alerts. Also serves the student's
 * notification inbox over REST. Owns its own notification store; users are
 * referenced by id/email only (they live in auth-service).
 */
@SpringBootApplication
@EnableKafka
public class QuizmasterNotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuizmasterNotificationServiceApplication.class, args);
    }
}
