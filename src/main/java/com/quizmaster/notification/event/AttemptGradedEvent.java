package com.quizmaster.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Consumed from {@code quiz.attempt.graded}. Only the fields notification-
 * service needs are declared; unknown fields (e.g. per-answer results) are
 * ignored by the JSON deserializer. Mirror of grading-service's event.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttemptGradedEvent {
    private String attemptUuid;
    private Long studentUserId;
    private String studentEmail;
    private String quizTitle;
    private boolean autoSubmitted;
    private BigDecimal marksObtained;
    private BigDecimal totalMarksPossible;
    private BigDecimal percentage;
    private Boolean isPassed;
    private int pendingReviewCount;
}
