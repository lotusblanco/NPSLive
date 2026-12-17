package com.npclife.llm;

import java.util.List;

/**
 * Immutable chat-completion request routed for a specific NPC.
 */
public record LlmRequest(
        String npcId,
        String systemPrompt,
        String userPrompt,
        List<Message> history,
        String cacheKeyHint
) {
    public record Message(String role, String content) {
    }
}
