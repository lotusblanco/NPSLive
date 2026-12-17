package com.npclife.llm;

import java.util.Locale;

/**
 * Built-in presets for supported OpenAI-compatible cloud LLM providers.
 * Base URLs and model names can always be overridden in user configuration without recompiling.
 */
public enum LlmProviderPreset {
    GROQ("groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    OPENROUTER("openrouter", "https://openrouter.ai/api/v1", "meta-llama/llama-3.3-70b-instruct:free"),
    CUSTOM("custom", "", "");

    private final String id;
    private final String defaultBaseUrl;
    private final String defaultModel;

    LlmProviderPreset(String id, String defaultBaseUrl, String defaultModel) {
        this.id = id;
        this.defaultBaseUrl = defaultBaseUrl;
        this.defaultModel = defaultModel;
    }

    public String id() {
        return id;
    }

    public String defaultBaseUrl() {
        return defaultBaseUrl;
    }

    public String defaultModel() {
        return defaultModel;
    }

    public static LlmProviderPreset fromString(String value) {
        if (value == null || value.isBlank()) {
            return CUSTOM;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (LlmProviderPreset preset : values()) {
            if (preset.id.equals(normalized)) {
                return preset;
            }
        }
        return CUSTOM;
    }
}
