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

    /** Frontend route of a student's result page. */
    private static String resultUrl(String attemptUuid) {
        return "/student/results/" + attemptUuid;
    }

    /**
     * One notification per attempt: when its result is ready. If essays still
     * need an instructor, the essay.graded listener sends it once they're done.
     * An auto-submitted attempt says why it was handed in.
     */
    @KafkaListener(topics = KafkaTopics.ATTEMPT_GRADED, groupId = "notification-service",
            containerFactory = "attemptGradedFactory")
    public void onAttemptGraded(AttemptGradedEvent event) {
        String actionUrl = resultUrl(event.getAttemptUuid());
        String quiz = event.getQuizTitle() != null ? event.getQuizTitle() : "your quiz";
        boolean pending = event.getPendingReviewCount() > 0;

        if (event.isAutoSubmitted()) {
            boolean tabSwitch = Boolean.TRUE.equals(event.getFlaggedSuspicious());
            String why = tabSwitch
                    ? "Your attempt at \"" + quiz + "\" was submitted for you after you left the quiz tab "
                        + (event.getTabSwitchCount() != null ? event.getTabSwitchCount() : 3) + " times. "
                    : "Time ran out on \"" + quiz + "\", so your answers were submitted. ";
            notificationService.create(event.getStudentUserId(), event.getStudentEmail(),
                    NotificationType.QUIZ_AUTO_SUBMITTED,
                    tabSwitch ? "Quiz submitted for you" : "Time ran out",
                    why + (pending ? "Your result will be ready once your instructor grades the written answers."
                                   : resultLine(event)),
                    actionUrl, event.getAttemptUuid(), "ATTEMPT");
            return;
        }

        if (!pending) {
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

    /**
     * Grading single essays is not news on its own; the student hears once,
     * when the last essay is graded and the final result exists.
     */
    @KafkaListener(topics = KafkaTopics.ESSAY_GRADED, groupId = "notification-service",
            containerFactory = "essayGradedFactory")
    public void onEssayGraded(EssayGradedEvent event) {
        if (!event.isAllEssaysGraded()) {
            log.debug("Essay graded for attempt {}; others still pending", event.getAttemptUuid());
            return;
        }
        String quiz = event.getQuizTitle() != null ? event.getQuizTitle() : "your quiz";
        notificationService.create(event.getStudentUserId(), event.getStudentEmail(),
                NotificationType.QUIZ_RESULT_READY,
                "Result ready",
                "Your instructor finished grading \"" + quiz + "\". Your final result is ready.",
                resultUrl(event.getAttemptUuid()), event.getAttemptUuid(), "ATTEMPT");
    }

    private String resultLine(AttemptGradedEvent e) {
        if (e.getPendingReviewCount() > 0) {
            return "Some answers are awaiting manual grading.";
        }
        return "Score: " + plain(e.getMarksObtained()) + "/" + plain(e.getTotalMarksPossible())
                + (Boolean.TRUE.equals(e.getIsPassed()) ? " (Passed)" : " (Not passed)") + ".";
    }

    /** 5.00 -> "5", 2.50 -> "2.5". */
    private static String plain(java.math.BigDecimal v) {
        return v == null ? "0" : v.stripTrailingZeros().toPlainString();
    }
}
