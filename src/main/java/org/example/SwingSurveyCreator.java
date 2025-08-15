
package org.example;

import javax.swing.*;
        import java.awt.*;
        import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SwingSurveyCreator extends JFrame {
    private final List<JTextField> questionFields;
    private final List<List<JTextField>> optionsFieldsPerQuestion;
    private final JTextField delayField;
    private final JButton createButton;
    private final JButton useGptButton;
    private final SurveyBot bot;

    public SwingSurveyCreator(SurveyBot bot) {
        this.bot = bot;
        setTitle("יצירת סקר");
        setSize(600, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        questionFields = new ArrayList<>();
        optionsFieldsPerQuestion = new ArrayList<>();

        for (int q = 0; q < 3; q++) {
            JTextField questionField = new JTextField(40);
            questionFields.add(questionField);
            add(new JLabel("שאלה " + (q + 1) + ":"));
            add(questionField);

            List<JTextField> optionFields = new ArrayList<>();
            add(new JLabel("תשובות אפשריות לשאלה " + (q + 1) + " (לפחות 2 עד 4):"));
            for (int i = 0; i < 4; i++) {
                JTextField optionField = new JTextField(30);
                optionFields.add(optionField);
                add(optionField);
            }
            optionsFieldsPerQuestion.add(optionFields);
        }

        delayField = new JTextField("0", 5);
        createButton = new JButton("צור ושלח סקר");
        useGptButton = new JButton("צור שאלות עם GPT");

        add(new JLabel("עיכוב בשליחה (בדקות):"));
        add(delayField);
        add(createButton);
        add(useGptButton);

        createButton.addActionListener(e -> createSurveyManually());
        useGptButton.addActionListener(e -> createSurveyWithGPT());
    }

    private void createSurveyManually() {
        if (SurveyController.hasActiveSurvey()) {
            JOptionPane.showMessageDialog(this, "כבר יש סקר פעיל בקהילה.");
            return;
        }

        int delayMinutes = parseDelay();
        List<Survey.SurveyQuestion> questions = new ArrayList<>();

        for (int i = 0; i < questionFields.size(); i++) {
            String question = questionFields.get(i).getText().trim();
            List<String> options = new ArrayList<>();
            for (JTextField field : optionsFieldsPerQuestion.get(i)) {
                String opt = field.getText().trim();
                if (!opt.isEmpty()) {
                    options.add(opt);
                }
            }
            if (!question.isEmpty() && options.size() >= 2 && options.size() <= 4) {
                questions.add(new Survey.SurveyQuestion(question, options));
            }
        }

        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "יש להזין לפחות שאלה אחת עם בין 2 ל-4 תשובות.");
            return;
        }

        Survey survey = new Survey(questions);
        scheduleSurveySend(survey, delayMinutes);
    }

    private void createSurveyWithGPT() {
        if (SurveyController.hasActiveSurvey()) {
            JOptionPane.showMessageDialog(this, "כבר יש סקר פעיל בקהילה.");
            return;
        }

        String topic = JOptionPane.showInputDialog(this, "הזן נושא כללי לסקר:");
        if (topic == null || topic.trim().isEmpty()) return;

        Survey survey;
        try {
            survey = GPTSurveyGenerator.generateSurvey(topic.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "שגיאה בקבלת סקר מ-GPT.");
            return;
        }

        int delayMinutes = parseDelay();
        scheduleSurveySend(survey, delayMinutes);
    }

    private int parseDelay() {
        try {
            return Integer.parseInt(delayField.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void scheduleSurveySend(Survey survey, int delayMinutes) {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (survey.isOpen()) {
                    bot.sendSurveyToAll(survey);

                }
            }
        }, delayMinutes * 60L * 1000L);
    }
}
