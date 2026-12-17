package com.npclife.llm;

/**
 * Result of an LLM request or deterministic fallback when LLM is disabled/unavailable.
 */
public record LlmResponse(
        boolean fromLlm,
        boolean fromCache,
        String text,
        String providerUsed,
        String modelUsed,
        String fallbackReason
) {
    public static LlmResponse live(String text, String providerUsed, String modelUsed) {
        return new LlmResponse(true, false, text, providerUsed, modelUsed, null);
    }

    public static LlmResponse cached(String text, String providerUsed, String modelUsed) {
        return new LlmResponse(true, true, text, providerUsed, modelUsed, null);
    }

    public static LlmResponse fallback(String text, String reason) {
        return new LlmResponse(false, false, text, "offline-fallback", "none", reason);
    }
}
