package com.npclife.ai;

import com.npclife.core.NpcCharacterId;
import com.npclife.llm.LlmRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Отдельная память и контекст диалога для одного NPC.
 * Каждый NPC имеет свой собственный экземпляр — контексты не перемешиваются между персонажами.
 * Хранит системный промпт (личность, профессию) и историю общения с игроками.
 */
public final class NpcAiContext {
    private static final int MAX_HISTORY_MESSAGES = 20;

    private final NpcCharacterId characterId;
    private final String systemPrompt;
    private final List<LlmRequest.Message> conversationHistory;
    private final List<String> recentMemoryEvents;

    public NpcAiContext(NpcCharacterId characterId, String systemPrompt, List<String> recentMemoryEvents) {
        this.characterId = characterId;
        this.systemPrompt = systemPrompt;
        this.recentMemoryEvents = new ArrayList<>(recentMemoryEvents != null ? recentMemoryEvents : List.of());
        this.conversationHistory = new ArrayList<>();
    }

    public NpcCharacterId characterId() {
        return characterId;
    }

    public String systemPrompt() {
        return systemPrompt;
    }

    public List<LlmRequest.Message> conversationHistory() {
        return Collections.unmodifiableList(conversationHistory);
    }

    public List<String> recentMemoryEvents() {
        return Collections.unmodifiableList(recentMemoryEvents);
    }

    /**
     * Добавляет сообщение игрока в историю диалога этого NPC.
     */
    public void addUserMessage(String playerName, String text) {
        conversationHistory.add(new LlmRequest.Message("user", playerName + ": " + text));
        trimHistory();
    }

    /**
     * Добавляет ответ NPC в историю диалога.
     */
    public void addAssistantMessage(String text) {
        conversationHistory.add(new LlmRequest.Message("assistant", text));
        trimHistory();
    }

    /**
     * Строит {@link LlmRequest} с текущим системным промптом и историей диалога.
     */
    public LlmRequest buildRequest(String userPrompt, String cacheKeyHint) {
        return new LlmRequest(
                characterId.name(),
                systemPrompt,
                userPrompt,
                new ArrayList<>(conversationHistory),
                cacheKeyHint
        );
    }

    /**
     * Обновляет недавние события памяти (из {@link com.npclife.entity.NpcMemoryLog}),
     * чтобы LLM видел свежие воспоминания NPC.
     */
    public void updateMemoryEvents(List<String> events) {
        this.recentMemoryEvents.clear();
        this.recentMemoryEvents.addAll(events != null ? events : List.of());
    }

    private void trimHistory() {
        while (conversationHistory.size() > MAX_HISTORY_MESSAGES) {
            conversationHistory.remove(0);
        }
    }
}