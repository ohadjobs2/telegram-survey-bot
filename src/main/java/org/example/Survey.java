package org.example;

import java.util.List;

public class Survey {
    public enum Status { OPEN, CLOSED }

    private final List<SurveyQuestion> questions;
    private Status status;

    public Survey(List<SurveyQuestion> questions) {
        this.questions = questions;
        this.status = Status.OPEN;
    }

    public List<SurveyQuestion> getQuestions() {
        return questions;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isOpen() {
        return status == Status.OPEN;
    }

    public void close() {
        this.status = Status.CLOSED;
    }

    public static class SurveyQuestion {
        private final String questionText;
        private final List<String> options;

        public SurveyQuestion(String questionText, List<String> options) {
            this.questionText = questionText;
            this.options = options;
        }

        public String getQuestionText() {
            return questionText;
        }

        public List<String> getOptions() {
            return options;
        }
    }
}
