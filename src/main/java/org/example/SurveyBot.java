package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.polls.SendPoll;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.polls.PollAnswer;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.*;

public class SurveyBot extends TelegramLongPollingBot {
    private final CommunityManager communityManager;
    private SwingSurveyCreator gui;
    private Thread surveyCloseThread = null;

    private static final String BOT_TOKEN = "7587147769:AAFXBQgrb4zzJPDlrPCQVTalLQ2ygu7CbzQ";
    private static final String BOT_USERNAME = "review111_bot";

    // pollId -> questionIndex mapping
    private final Map<String, Integer> pollIdToQuestionIndex = new HashMap<>();

    public SurveyBot(CommunityManager communityManager) {
        this.communityManager = communityManager;
    }

    public void setGui(SwingSurveyCreator gui) {
        this.gui = gui;
    }

    @Override
    public String getBotToken() {
        return BOT_TOKEN;
    }

    @Override
    public String getBotUsername() {
        return BOT_USERNAME;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            Long chatId = update.getMessage().getChatId();
            String text = update.getMessage().getText();

            if (text.equalsIgnoreCase("/start") || text.equalsIgnoreCase("היי") || text.equalsIgnoreCase("hi")) {
                boolean added = communityManager.addMember(chatId);
                if (added) {
                    int size = communityManager.getCommunitySize();
                    String welcome = "👋 משתמש חדש הצטרף לקהילה!\nמספר חברים כעת: " + size;
                    broadcastMessage(welcome);
                }
            }
        }

        if (update.hasPollAnswer()) {
            PollAnswer pollAnswer = update.getPollAnswer();
            String pollId = pollAnswer.getPollId();
            List<Integer> optionIds = pollAnswer.getOptionIds();

            if (pollId != null && !optionIds.isEmpty()) {
                SurveyController.addVote(pollId, optionIds.get(0));

                Survey activeSurvey = SurveyController.getActiveSurvey();
                int totalVotes = SurveyController.getVoteCounts().values().stream().mapToInt(Integer::intValue).sum();
                int totalMembers = communityManager.getCommunitySize();

                if (activeSurvey != null &&
                        totalVotes >= totalMembers * activeSurvey.getQuestions().size()) {
                    if (surveyCloseThread != null && surveyCloseThread.isAlive()) {
                        surveyCloseThread.interrupt();
                    }
                    SurveyController.closeSurveyAndShowResults();
                }
            }
        }
    }

    public void sendSurveyToAll(Survey survey) {
        if (communityManager.getCommunitySize() < 3) {
            System.out.println("יש צורך בלפחות 3 משתמשים כדי לשלוח סקר.");
            return;
        }
        Set<Long> members = communityManager.getAllMembers();
        List<Survey.SurveyQuestion> questions = survey.getQuestions();

        pollIdToQuestionIndex.clear();

        if (surveyCloseThread != null && surveyCloseThread.isAlive()) {
            surveyCloseThread.interrupt();
        }

        surveyCloseThread = new Thread(() -> {
            try {
                Thread.sleep(5 * 60 * 1000);
                SurveyController.closeSurveyAndShowResults();
            } catch (InterruptedException ignored) {
            }
        });
        surveyCloseThread.start();

        for (int i = 0; i < questions.size(); i++) {
            Survey.SurveyQuestion question = questions.get(i);

            for (Long chatId : members) {
                SendPoll poll = new SendPoll();
                poll.setChatId(chatId.toString());
                poll.setQuestion(question.getQuestionText());
                poll.setOptions(question.getOptions());
                poll.setIsClosed(false);
                poll.setIsAnonymous(false);

                try {
                    Message sentMsg = execute(poll);
                    if (sentMsg.getPoll() != null) {
                        pollIdToQuestionIndex.put(sentMsg.getPoll().getId(), i);

                    }
                } catch (TelegramApiException e) {
                    e.printStackTrace();
                }
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
        }

        SurveyController.createSurvey(survey, pollIdToQuestionIndex);
    }

    private void broadcastMessage(String text) {
        Set<Long> members = communityManager.getAllMembers();
        for (Long chatId : members) {
            try {
                execute(new org.telegram.telegrambots.meta.api.methods.send.SendMessage(chatId.toString(), text));
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }
}



