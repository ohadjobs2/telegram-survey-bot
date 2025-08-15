package org.example;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class GPTSurveyGenerator {
    private static final String API_BASE_URL = "https://app.seker.live/fm1/send-message";
    private static final String USER_ID = "329150866";

    public static Survey generateSurvey(String topic) throws Exception {
        String prompt = "כתוב סקר עם בין 1 ל-3 שאלות בנושא '" + topic + "' בפורמט JSON בלבד כך:\n" +
                "{\n" +
                "  \"questions\": [\n" +
                "    { \"question\": \"שאלה כאן\", \"options\": [\"תשובה 1\", \"תשובה 2\"] },\n" +
                "    { \"question\": \"שאלה נוספת\", \"options\": [\"תשובה 1\", \"תשובה 2\"] }\n" +
                "  ]\n" +
                "}";

        String encodedPrompt = URLEncoder.encode(prompt, StandardCharsets.UTF_8.toString());
        String urlString = API_BASE_URL + "?id=" + USER_ID + "&text=" + encodedPrompt;

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder responseBuilder = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            responseBuilder.append(line);
        }
        br.close();

        String rawResponse = responseBuilder.toString();

        JSONObject outerJson = new JSONObject(rawResponse);
        String extra = outerJson.getString("extra");
        extra = extra.replace("```json", "").replace("```", "").trim();

        JSONObject json = new JSONObject(extra);
        JSONArray questionsArray = json.getJSONArray("questions");

        List<Survey.SurveyQuestion> questions = new ArrayList<>();
        for (int i = 0; i < questionsArray.length(); i++) {
            JSONObject q = questionsArray.getJSONObject(i);
            String questionText = q.getString("question");
            JSONArray opts = q.getJSONArray("options");
            List<String> options = new ArrayList<>();
            for (int j = 0; j < opts.length(); j++) {
                options.add(opts.getString(j));
            }
            if (!questionText.isEmpty() && options.size() >= 2 && options.size() <= 4) {
                questions.add(new Survey.SurveyQuestion(questionText, options));
            }
        }

        if (questions.isEmpty()) throw new Exception("לא התקבלו שאלות תקינות מג׳יפיטי");
        return new Survey(questions);
    }
}
