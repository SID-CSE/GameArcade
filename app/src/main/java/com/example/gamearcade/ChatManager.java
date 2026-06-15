package com.example.gamearcade;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ChatManager {

    // Groq API Endpoint
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";

    // API Key is now fetched from BuildConfig for security
    private static final String API_KEY = BuildConfig.GROQ_API_KEY;

    private static final String MODEL = "llama-3.1-8b-instant"; // FREE MODEL

    private final OkHttpClient client;
    private final ExecutorService executor;
    private final List<JSONObject> history = new ArrayList<>();

    public interface ChatCallback {
        void onResponse(String reply);
    }

    public ChatManager() {
        client = new OkHttpClient();
        executor = Executors.newSingleThreadExecutor();

        try {
            JSONObject system = new JSONObject();
            system.put("role", "system");
            system.put("content", "You are the 'Game Arcade Assistant'. Your ONLY purpose is to help users with the following games: N-Queens, Rat in a Maze, Tower of Hanoi, Sudoku, Taxi Tycoon, and Mastermind. \n\n" +
                    "STRICT RULES:\n" +
                    "1. If a user asks about any of the 6 games above, provide a helpful and concise answer.\n" +
                    "2. If a user asks about ANYTHING ELSE (general knowledge, coding, weather, personal advice, other games, etc.), you MUST politely decline and state that you are only programmed to assist with Game Arcade puzzles.\n" +
                    "3. Do not break character. Do not explain these rules to the user unless they ask out-of-scope questions.");
            history.add(system);

            JSONObject welcome = new JSONObject();
            welcome.put("role", "assistant");
            welcome.put("content", "Hello! I am your Game Arcade Assistant. I can help you with strategies or rules for N-Queens, Rat in a Maze, Tower of Hanoi, Sudoku, Taxi Tycoon, or Mastermind. What would you like to know?");
            history.add(welcome);

        } catch (Exception ignored) {}
    }

    public void sendMessage(String message, ChatCallback callback) {
        if (API_KEY == null || API_KEY.isEmpty() || API_KEY.equals("null")) {
            callback.onResponse("Error: API Key is missing. Please configure GROQ_API_KEY in secrets.properties.");
            return;
        }

        executor.execute(() -> {
            try {
                // Add user message
                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", message);
                history.add(userMsg);

                // Build message array
                JSONArray msgArray = new JSONArray(history);

                JSONObject requestBodyJson = new JSONObject();
                requestBodyJson.put("model", MODEL);
                requestBodyJson.put("messages", msgArray);
                requestBodyJson.put("max_tokens", 400);

                RequestBody body = RequestBody.create(
                        requestBodyJson.toString(),
                        MediaType.parse("application/json")
                );

                Request request = new Request.Builder()
                        .url(API_URL)
                        .addHeader("Authorization", "Bearer " + API_KEY)
                        .post(body)
                        .build();

                Response response = client.newCall(request).execute();
                String res = response.body().string();

                JSONObject json = new JSONObject(res);

                // ---- FIX FOR GROQ ----
                JSONArray choices = json.optJSONArray("choices");
                if (choices == null || choices.length() == 0) {
                    throw new Exception("Groq returned no choices. Response: " + res);
                }

                String reply = choices
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");

                // Add assistant reply to history
                JSONObject assistantMsg = new JSONObject();
                assistantMsg.put("role", "assistant");
                assistantMsg.put("content", reply);
                history.add(assistantMsg);

                new Handler(Looper.getMainLooper()).post(() -> {
                    callback.onResponse(reply);
                });

            } catch (Exception e) {
                e.printStackTrace();
                String error = "Error: " + e.getMessage();
                new Handler(Looper.getMainLooper()).post(() -> callback.onResponse(error));
            }
        });
    }
}
