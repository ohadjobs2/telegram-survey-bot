package org.example;

import javax.swing.*;
import java.util.*;

public class SurveyController {
    private static Survey activeSurvey = null;
    private static final Map<String, Integer> voteCounts = new HashMap<>();
    private static final Map<String, Integer> pollIdToQuestionIndex = new HashMap<>();

    private static SurveyResultsDisplayer resultsWindow = null;

    public static boolean createSurvey(Survey survey, Map<String, Integer> pollMap) {
        if (activeSurvey != null && activeSurvey.isOpen()) {
            return false;
        }
        activeSurvey = survey;
        voteCounts.clear();
        pollIdToQuestionIndex.clear();
        pollIdToQuestionIndex.putAll(pollMap);

        resultsWindow = new SurveyResultsDisplayer(activeSurvey, Collections.unmodifiableMap(voteCounts));
        SwingUtilities.invokeLater(() -> resultsWindow.setVisible(true));
        return true;
    }

    public static void addVote(String pollId, int optionIndex) {
        if (!pollIdToQuestionIndex.containsKey(pollId)) return;

        int questionIndex = pollIdToQuestionIndex.get(pollId);
        Survey.SurveyQuestion question = activeSurvey.getQuestions().get(questionIndex);
        String optionText = question.getOptions().get(optionIndex);
        String label = String.format("%s: %s", question.getQuestionText(), optionText);

        voteCounts.put(label, voteCounts.getOrDefault(label, 0) + 1);

        if (resultsWindow != null) {
            resultsWindow.updateVoteCounts(Collections.unmodifiableMap(voteCounts));
        }
    }

    public static void closeSurveyAndShowResults() {
        if (activeSurvey != null) {
            activeSurvey.close();
        }
    }

    public static Survey getActiveSurvey() {
        return activeSurvey;
    }

    public static Map<String, Integer> getVoteCounts() {
        return Collections.unmodifiableMap(voteCounts);
    }

    public static boolean hasActiveSurvey() {
        return activeSurvey != null && activeSurvey.isOpen();
    }

    public static Map<String, Integer> getPollIdToQuestionIndex() {
        return Collections.unmodifiableMap(pollIdToQuestionIndex);
    }
}
