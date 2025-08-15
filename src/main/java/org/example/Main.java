package org.example;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            CommunityManager communityManager = new CommunityManager();
            SurveyBot bot = new SurveyBot(communityManager);

            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);

            try {
                botsApi.registerBot(bot);
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("Error removing old webhook")) {
                } else {
                    throw e;
                }
            }

            SwingUtilities.invokeLater(() -> {
                SwingSurveyCreator gui = new SwingSurveyCreator(bot);
                bot.setGui(gui);
                gui.setVisible(true);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
