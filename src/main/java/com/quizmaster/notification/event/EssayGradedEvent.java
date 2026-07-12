package com.quizmaster.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Consumed from {@code quiz.essay.graded}. Mirror of grading-service's event. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EssayGradedEvent {
    private String attemptUuid;
    private Long studentUserId;
    private String studentEmail;
    private String quizTitle;
    private String questionUuid;
    private BigDecimal marksAwarded;
    private BigDecimal maxMarks;
    private Boolean isCorrect;
    private String note;
    private boolean allEssaysGraded;
}
