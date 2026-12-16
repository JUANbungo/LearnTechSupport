package com.learntech.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Talks to the real Mistral API. If no API key is configured or the API is
 * unreachable, callers fall back to local rule-based coaching so the lab
 * always works offline.
 */
public class MistralTutor {

    public static class ChatMessage {
        public final String role;
        public final String content;

        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }

    private static final String API_URL = "https://api.mistral.ai/v1/chat/completions";
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Gson gson = new Gson();

    public MistralTutor(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = (model == null || model.isBlank()) ? "mistral-small-latest" : model;
    }

    public static MistralTutor fromEnvironment() {
        return new MistralTutor(System.getenv("MISTRAL_API_KEY"), System.getenv("MISTRAL_MODEL"));
    }

    public boolean isAvailable() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String getModel() {
        return model;
    }

    /** Returns the assistant reply, or null when the AI cannot be reached. */
    public String chat(List<ChatMessage> messages) {
        if (!isAvailable()) {
            return null;
        }
        try {
            JsonObject body = new JsonObject();
            body.addProperty("model", model);
            body.addProperty("temperature", 0.3);
            body.addProperty("max_tokens", 500);
            JsonArray arr = new JsonArray();
            for (ChatMessage m : messages) {
                JsonObject o = new JsonObject();
                o.addProperty("role", m.role);
                o.addProperty("content", m.content);
                arr.add(o);
            }
            body.add("messages", arr);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return null;
            }
            JsonObject root = gson.fromJson(response.body(), JsonObject.class);
            return root.getAsJsonArray("choices").get(0).getAsJsonObject()
                .getAsJsonObject("message").get("content").getAsString().trim();
        } catch (Exception e) {
            return null;
        }
    }
}
