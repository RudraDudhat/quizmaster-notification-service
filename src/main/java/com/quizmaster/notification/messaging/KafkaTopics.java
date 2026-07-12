package com.quizmaster.notification.messaging;

public final class KafkaTopics {
    private KafkaTopics() {}
    public static final String ATTEMPT_GRADED = "quiz.attempt.graded";
    public static final String ESSAY_GRADED = "quiz.essay.graded";
}
