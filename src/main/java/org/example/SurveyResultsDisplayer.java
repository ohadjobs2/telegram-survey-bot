package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SurveyResultsDisplayer extends JFrame {
    private final JPanel mainPanel;
    private final Survey survey;
    private Map<String, Integer> currentVoteCounts;

    public SurveyResultsDisplayer(Survey survey, Map<String, Integer> initialVoteCounts) {
        this.survey = survey;
        this.currentVoteCounts = initialVoteCounts;
        setTitle("תוצאות הסקר");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        add(new JScrollPane(mainPanel));
        buildUI();
    }

    private void buildUI() {
        mainPanel.removeAll();

        JLabel header = new JLabel("תוצאות הצבעה:");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(header);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        int totalVotes = currentVoteCounts.values().stream().mapToInt(Integer::intValue).sum();
        if (totalVotes == 0) {
            JLabel noVotes = new JLabel("אין הצבעות להצגה עדיין.");
            noVotes.setFont(new Font("Arial", Font.PLAIN, 14));
            mainPanel.add(noVotes);
        } else {
            List<Map.Entry<String, Integer>> sortedOptions = currentVoteCounts.entrySet().stream()
                    .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                    .collect(Collectors.toList());

            for (Map.Entry<String, Integer> entry : sortedOptions) {
                String label = entry.getKey();
                int votes = entry.getValue();
                int percent = (int) ((votes * 100.0f) / totalVotes);

                JPanel optionPanel = new JPanel(new BorderLayout());
                optionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel optionLabel = new JLabel(String.format("%s — %d קולות (%d%%)", label, votes, percent));
                optionLabel.setPreferredSize(new Dimension(300, 20));

                JProgressBar progressBar = new JProgressBar(0, 100);
                progressBar.setValue(percent);
                progressBar.setStringPainted(true);

                optionPanel.add(optionLabel, BorderLayout.WEST);
                optionPanel.add(progressBar, BorderLayout.CENTER);

                mainPanel.add(optionPanel);
                mainPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void updateVoteCounts(Map<String, Integer> newVoteCounts) {
        this.currentVoteCounts = newVoteCounts;
        SwingUtilities.invokeLater(this::buildUI);
    }
}
