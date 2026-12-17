package com.npclife.llm;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.npclife.config.LlmConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Provider-agnostic HTTP client for OpenAI-compatible /chat/completions endpoints
 * (works with Groq, OpenRouter, and any standard OpenAI-compatible cloud API).
 */
public final class OpenAiCompatibleClient {
    private static final Gson GSON = new Gson();
    private final HttpClient httpClient;

    public OpenAiCompatibleClient(int connectTimeoutSeconds) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(Math.max(2, connectTimeoutSeconds)))
                .build();
    }

    public String completeChat(LlmConfig config, LlmRequest request) {
        String baseUrl = config.getEffectiveBaseUrl();
        if (baseUrl.isBlank()) {
            throw new LlmException("Base URL is empty for provider " + config.getProvider(), 400, false, 0);
        }
        if (!config.hasUsableApiKey()) {
            throw new LlmException("API key is not configured", 401, false, 0);
        }

        JsonObject body = buildRequestJson(config, request);
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .timeout(Duration.ofSeconds(config.getRequestTimeoutSeconds()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + config.getApiKey().trim())
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body), StandardCharsets.UTF_8));

        if (LlmProviderPreset.fromString(config.getProvider()) == LlmProviderPreset.OPENROUTER) {
            builder.header("HTTP-Referer", "https://github.com/npclife/npc-life-mod");
            builder.header("X-Title", "NPC Life Minecraft Mod");
        }

        try {
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int status = response.statusCode();
            if (status == 429) {
                long retryAfter = parseRetryAfter(response);
                throw new LlmException("Rate limited (429) by provider " + config.getProvider(), status, true, retryAfter);
            }
            if (status >= 500) {
                throw new LlmException("Provider server error (" + status + ")", status, true, 0);
            }
            if (status < 200 || status >= 300) {
                throw new LlmException("Non-retryable API error (" + status + "): " + truncate(response.body()), status, false, 0);
            }
            return extractAssistantText(response.body());
        } catch (IOException e) {
            throw new LlmException("Network/timeout error calling LLM API: " + e.getMessage(), e, true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LlmException("LLM API request interrupted", e, false);
        }
    }

    private static JsonObject buildRequestJson(LlmConfig config, LlmRequest request) {
        JsonObject payload = new JsonObject();
        payload.addProperty("model", config.getEffectiveModel());
        payload.addProperty("temperature", config.getTemperature());
        payload.addProperty("max_tokens", config.getMaxTokens());

        JsonArray messages = new JsonArray();
        if (request.systemPrompt() != null && !request.systemPrompt().isBlank()) {
            JsonObject sys = new JsonObject();
            sys.addProperty("role", "system");
            sys.addProperty("content", request.systemPrompt());
            messages.add(sys);
        }
        if (request.history() != null) {
            for (LlmRequest.Message msg : request.history()) {
                JsonObject item = new JsonObject();
                item.addProperty("role", msg.role());
                item.addProperty("content", msg.content());
                messages.add(item);
            }
        }
        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", request.userPrompt());
        messages.add(user);

        payload.add("messages", messages);
        return payload;
    }

    private static String extractAssistantText(String rawJson) {
        try {
            JsonObject root = JsonParser.parseString(rawJson).getAsJsonObject();
            JsonArray choices = root.getAsJsonArray("choices");
            if (choices == null || choices.isEmpty()) {
                throw new LlmException("LLM response contained no choices", 502, true, 0);
            }
            JsonObject message = choices.get(0).getAsJsonObject().getAsJsonObject("message");
            String content = message.get("content").getAsString();
            if (content == null || content.isBlank()) {
                throw new LlmException("LLM response message was empty", 502, true, 0);
            }
            return content.trim();
        } catch (LlmException e) {
            throw e;
        } catch (Exception e) {
            throw new LlmException("Malformed JSON from LLM provider: " + e.getMessage(), e, false);
        }
    }

    private static long parseRetryAfter(HttpResponse<String> response) {
        return response.headers().firstValue("Retry-After")
                .map(val -> {
                    try {
                        return Math.max(1L, Long.parseLong(val.trim()));
                    } catch (NumberFormatException ignored) {
                        return 2L;
                    }
                })
                .orElse(2L);
    }

    private static String truncate(String s) {
        if (s == null) return "";
        return s.length() > 200 ? s.substring(0, 200) + "..." : s;
    }
}
