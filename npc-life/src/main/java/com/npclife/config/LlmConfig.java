package com.npclife.config;

import com.google.gson.annotations.SerializedName;
import com.npclife.llm.LlmProviderPreset;

/**
 * User-configurable LLM settings loaded from config/npclife-llm.json.
 * Never embeds real API keys in source code or mod jars.
 */
public final class LlmConfig {
    private boolean enabled = false;
    private String provider = LlmProviderPreset.GROQ.id();

    @SerializedName("base_url")
    private String baseUrl = LlmProviderPreset.GROQ.defaultBaseUrl();

    @SerializedName("api_key")
    private String apiKey = "";

    private String model = LlmProviderPreset.GROQ.defaultModel();
    private double temperature = 0.7;

    @SerializedName("max_tokens")
    private int maxTokens = 256;

    @SerializedName("request_timeout")
    private int requestTimeoutSeconds = 15;

    @SerializedName("max_requests_per_minute")
    private int maxRequestsPerMinute = 20;

    @SerializedName("per_npc_cooldown_seconds")
    private int perNpcCooldownSeconds = 12;

    @SerializedName("cache_ttl_seconds")
    private int cacheTtlSeconds = 120;

    @SerializedName("cache_max_entries")
    private int cacheMaxEntries = 256;

    @SerializedName("max_retries")
    private int maxRetries = 3;

    @SerializedName("max_queue_size")
    private int maxQueueSize = 32;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getEffectiveBaseUrl() {
        if (baseUrl != null && !baseUrl.isBlank()) {
            return trimTrailingSlash(baseUrl.trim());
        }
        return trimTrailingSlash(LlmProviderPreset.fromString(provider).defaultBaseUrl());
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public boolean hasUsableApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            return false;
        }
        return !apiKey.startsWith("PUT_YOUR_API_KEY");
    }

    public String getEffectiveModel() {
        if (model != null && !model.isBlank()) {
            return model.trim();
        }
        return LlmProviderPreset.fromString(provider).defaultModel();
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getTemperature() {
        return Math.max(0.0, Math.min(2.0, temperature));
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public int getMaxTokens() {
        return Math.max(16, maxTokens);
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    public int getRequestTimeoutSeconds() {
        return Math.max(2, requestTimeoutSeconds);
    }

    public void setRequestTimeoutSeconds(int requestTimeoutSeconds) {
        this.requestTimeoutSeconds = requestTimeoutSeconds;
    }

    public int getMaxRequestsPerMinute() {
        return Math.max(1, maxRequestsPerMinute);
    }

    public int getPerNpcCooldownSeconds() {
        return Math.max(1, perNpcCooldownSeconds);
    }

    public int getCacheTtlSeconds() {
        return Math.max(0, cacheTtlSeconds);
    }

    public int getCacheMaxEntries() {
        return Math.max(1, cacheMaxEntries);
    }

    public int getMaxRetries() {
        return Math.max(0, maxRetries);
    }

    public int getMaxQueueSize() {
        return Math.max(4, maxQueueSize);
    }

    private static String trimTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
