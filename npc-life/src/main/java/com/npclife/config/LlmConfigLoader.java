package com.npclife.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads and initializes config/npclife-llm.json from the user's Minecraft config directory.
 * Supports overriding the API key via the NPCLIFE_LLM_API_KEY environment variable.
 */
public final class LlmConfigLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("npclife-llm-config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final String FILE_NAME = "npclife-llm.json";
    public static final String ENV_API_KEY = "NPCLIFE_LLM_API_KEY";

    private LlmConfigLoader() {
    }

    public static LlmConfig loadOrCreate(Path configDir) {
        Path configPath = configDir.resolve(FILE_NAME);
        LlmConfig config;

        if (Files.exists(configPath)) {
            try {
                String raw = Files.readString(configPath, StandardCharsets.UTF_8);
                LlmConfig parsed = GSON.fromJson(raw, LlmConfig.class);
                config = parsed != null ? parsed : new LlmConfig();
            } catch (Exception e) {
                LOGGER.error("Failed to read {}, falling back to disabled LLM config: {}", configPath, e.getMessage());
                config = new LlmConfig();
                config.setEnabled(false);
            }
        } else {
            config = new LlmConfig();
            config.setEnabled(false);
            writeDefaultTemplate(configPath, config);
        }

        String envKey = System.getenv(ENV_API_KEY);
        if (!config.hasUsableApiKey() && envKey != null && !envKey.isBlank()) {
            config.setApiKey(envKey.trim());
        }

        return config;
    }

    private static void writeDefaultTemplate(Path configPath, LlmConfig config) {
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(config), StandardCharsets.UTF_8);
            LOGGER.info("Created default LLM config at {} (disabled until api_key is set).", configPath);
        } catch (IOException e) {
            LOGGER.warn("Could not write default LLM config template at {}: {}", configPath, e.getMessage());
        }
    }
}
