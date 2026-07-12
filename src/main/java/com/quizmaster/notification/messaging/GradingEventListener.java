package com.quizmaster.notification.messaging;

import com.quizmaster.notification.enums.NotificationType;
import com.quizmaster.notification.event.AttemptGradedEvent;
import com.quizmaster.notification.event.EssayGradedEvent;
import com.quizmaster.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GradingEventListener {

    private final NotificationService notificationService;

    @KafkaListener(topics = KafkaTopics.ATTEMPT_GRADED, groupId = "notification-service",
            containerFactory = "attemptGradedFactory", autoStartup = "${app.kafka.enabled:true}")
    public void onAttemptGraded(AttemptGradedEvent event) {
        String actionUrl = "/attempts/" + event.getAttemptUuid() + "/result";
        String quiz = event.getQuizTitle() != null ? event.getQuizTitle() : "your quiz";

        if (event.isAutoSubmitted()) {
            notificationService.create(event.getStudentUserId(), event.getStudentEmail(),
                    NotificationType.QUIZ_AUTO_SUBMITTED,
                    "Quiz auto-submitted",
                    "Your timed attempt for \"" + quiz + "\" was auto-submitted. " + resultLine(event),
                    actionUrl, event.getAttemptUuid(), "ATTEMPT");
            return;
        }

        // Manual submit: only announce the final result if nothing is still
        // awaiting manual essay grading — otherwise essay.graded will fire it.
        if (event.getPendingReviewCount() == 0) {
            notificationService.create(event.getStudentUserId(), event.getStudentEmail(),
                    NotificationType.QUIZ_RESULT_READY,
                    "Result ready",
                    "Your result for \"" + quiz + "\" is ready. " + resultLine(event),
                    actionUrl, event.getAttemptUuid(), "ATTEMPT");
        } else {
            log.debug("Attempt {} graded but {} essay(s) pending — deferring result-ready",
                    event.getAttemptUuid(), event.getPendingReviewCount());
        }
    }

    @KafkaListener(topics = KafkaTopics.ESSAY_GRADED, groupId = "notification-service",
            containerFactory = "essayGradedFactory", autoStartup = "${app.kafka.enabled:true}")
    public void onEssayGraded(EssayGradedEvent event) {
        String actionUrl = "/attempts/" + event.getAttemptUuid() + "/result";
        String quiz = event.getQuizTitle() != null ? event.getQuizTitle() : "your quiz";

        notificationService.create(event.getStudentUserId(), event.getStudentEmail(),
                NotificationType.QUIZ_GRADED,
                "Essay graded",
                "An essay in \"" + quiz + "\" was graded: " + event.getMarksAwarded()
                        + "/" + event.getMaxMarks() + "."
                        + (event.getNote() != null && !event.getNote().isBlank()
                                ? " Note: " + event.getNote() : ""),
                actionUrl, event.getAttemptUuid(), "ATTEMPT");

        if (event.isAllEssaysGraded()) {
            notificationService.create(event.getStudentUserId(), event.getStudentEmail(),
                    NotificationType.QUIZ_RESULT_READY,
                    "Result ready",
                    "All answers for \"" + quiz + "\" have been graded. Your final result is ready.",
                    actionUrl, event.getAttemptUuid(), "ATTEMPT");
        }
    }

    private String resultLine(AttemptGradedEvent e) {
        if (e.getPendingReviewCount() > 0) {
            return "Some answers are awaiting manual grading.";
        }
        return "Score: " + e.getMarksObtained() + "/" + e.getTotalMarksPossible()
                + (Boolean.TRUE.equals(e.getIsPassed()) ? " (Passed)" : " (Not passed)") + ".";
    }
}
