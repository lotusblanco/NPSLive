package com.npclife.ai;
import java.util.List;

import com.npclife.core.NpcCharacterId;
import com.npclife.entity.NpcEntity;
import com.npclife.llm.LlmGateway;
import com.npclife.llm.LlmRequest;
import com.npclife.llm.LlmResponse;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Util;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Менеджер ИИ-мозга NPC.
 * Хранит отдельный контекст диалога для каждого персонажа,
 * координирует асинхронные обращения к внешнему LLM через LlmGateway
 * и доставляет ответы в игровой чат.
 * Все API-запросы выполняются асинхронно, не блокируя игровой поток.
 */
public final class NpcAiManager {
    private static final int RESPONSE_MAX_LENGTH = 200;

    private final LlmGateway gateway;
    private final Map<NpcCharacterId, NpcAiContext> contexts = new EnumMap<>(NpcCharacterId.class);

    public NpcAiManager(LlmGateway gateway) {
        this.gateway = gateway;
        // Предварительно создаём контексты для всех 9 канонических NPC
        for (NpcCharacterId id : NpcCharacterId.values()) {
            contexts.put(id, createContext(id));
        }
    }

    private static NpcAiContext createContext(NpcCharacterId id) {
        String systemPrompt = buildSystemPrompt(id);
        return new NpcAiContext(id, systemPrompt, List.of());
    }

    private static String buildSystemPrompt(NpcCharacterId id) {
        StringBuilder sb = new StringBuilder();
        sb.append("Ты — ").append(id.displayNameRu()).append(", житель поселения в мире Minecraft. ");
        sb.append("Твоя профессия: ").append(id.profession().displayNameRu()).append(". ");
        sb.append("Отвечай по-русски, кратко (1-2 предложения), в роли своего персонажа. ");
        sb.append("Не упоминай, что ты ИИ или языковая модель. ");
        sb.append("Ты находишься в игре Minecraft, общаешься с игроками в локальном чате. ");
        sb.append("Будь дружелюбным, но оставайся в образе ").append(id.displayNameRu()).append(".");
        return sb.toString();
    }

    /**
     * Возвращает контекст диалога для указанного NPC, либо null, если контекст не найден.
     */
    public NpcAiContext getContext(NpcCharacterId characterId) {
        return contexts.get(characterId);
    }

    /**
     * Обрабатывает входящее сообщение игрока для указанного NPC.
     * Возвращает CompletableFuture с текстом ответа NPC (или null, если LLM недоступен).
     * Выполнение асинхронное — не блокирует игровой поток.
     */
    public CompletableFuture<String> generateResponse(NpcCharacterId characterId, ServerPlayerEntity speaker, String message) {
        NpcAiContext context = contexts.get(characterId);
        if (context == null) {
            return CompletableFuture.completedFuture(null);
        }

        context.addUserMessage(speaker.getName().getString(), message);

        LlmRequest request = context.buildRequest(
                message,
                "say|" + characterId.name() + "|" + message.hashCode()
        );

        return gateway.requestReplyAsync(request, () ->
                context.characterId().displayNameRu() + " молча кивает."
        ).thenApplyAsync(response -> {
            String text = response.text();
            if (text != null && !text.isBlank()) {
                if (text.length() > RESPONSE_MAX_LENGTH) {
                    text = text.substring(0, RESPONSE_MAX_LENGTH) + "…";
                }
                context.addAssistantMessage(text);
            }
            return text;
        }, Util.getMainWorkerExecutor());
    }

    /**
     * Синхронно обновляет недавние события памяти из сущности NPC,
     * чтобы LLM видел свежие воспоминания перед генерацией ответа.
     */
    public void syncMemoryFromEntity(NpcEntity npc) {
        NpcAiContext context = contexts.get(npc.getCharacterId());
        if (context != null && npc.getMemoryLog() != null) {
            context.updateMemoryEvents(npc.getMemoryLog().getEvents());
        }
    }
}
