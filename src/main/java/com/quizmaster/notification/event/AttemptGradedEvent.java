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

    // Facts about the attempt itself, carried through so read models
    // (analytics) can show them. Plain numbers on purpose: no date parsing
    // differences between services.
    private Integer attemptNumber;
    private Long timeTakenSeconds;
    private Long submittedAtEpochMs;
    // Anti-cheat signals recorded while the attempt was in progress.
    private Integer tabSwitchCount;
    private Boolean flaggedSuspicious;
    private BigDecimal marksObtained;
    private BigDecimal totalMarksPossible;
    private BigDecimal percentage;
    private Boolean isPassed;
    private int pendingReviewCount;
}
