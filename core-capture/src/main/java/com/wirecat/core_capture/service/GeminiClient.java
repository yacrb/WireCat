package com.wirecat.core_capture.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.github.cdimascio.dotenv.Dotenv;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Optional, explicitly enabled external analysis of a user-selected packet. */
public final class GeminiClient {
    private static final Dotenv ENV = Dotenv.configure().ignoreIfMissing().load();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private static final Gson JSON = new Gson();

    private GeminiClient() {}

    public static boolean isEnabled() {
        return Boolean.parseBoolean(ENV.get("WIRECAT_ENABLE_AI", "false"));
    }

    public static String analyzePacket(String packetData) throws Exception {
        if (!isEnabled()) throw new IllegalStateException("External analysis is disabled.");
        String key = ENV.get("GEMINI_API_KEY");
        String model = ENV.get("GEMINI_MODEL");
        if (key == null || key.isBlank() || model == null || !model.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalStateException("Configure GEMINI_API_KEY and a valid GEMINI_MODEL.");
        }
        JsonObject body = new JsonObject();
        body.add("contents", JSON.toJsonTree(new Object[]{
                java.util.Map.of("parts", new Object[]{java.util.Map.of("text", packetData)})
        }));
        body.add("generationConfig", JSON.toJsonTree(java.util.Map.of("maxOutputTokens", 500)));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                        + model + ":generateContent"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", key)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            // Provider bodies can contain submitted traffic. Do not echo them to logs/UI.
            throw new IllegalStateException("Gemini request failed (HTTP " + response.statusCode() + ").");
        }
        try {
            JsonObject result = JSON.fromJson(response.body(), JsonObject.class);
            return result.getAsJsonArray("candidates").get(0).getAsJsonObject()
                    .getAsJsonObject("content").getAsJsonArray("parts").get(0)
                    .getAsJsonObject().get("text").getAsString();
        } catch (RuntimeException malformed) {
            throw new IllegalStateException("Gemini returned no readable analysis.");
        }
    }
}
