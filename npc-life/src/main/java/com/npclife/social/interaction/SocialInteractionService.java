package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import com.npclife.core.Profession;
import com.npclife.entity.NpcEntity;
import com.npclife.social.RelationshipState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

/**
 * Серверная логика социальных действий.
 * <p>
 * Все действия — ЗАГЛУШКИ: сервис только принимает запрос, получает ответ получателя
 * (NPC — заглушка {@link SocialDecision}, игрок — через окно 1/2) и показывает результат.
 * Реальные эффекты (предметы, крафт, одежда, душ, туалет) будут подключены в
 * {@link #onResolved}.
 */
public final class SocialInteractionService {
    public static final double MAX_DISTANCE = 8.0D;
    static final int PROMPT_TIMEOUT_TICKS = 600; // 30 секунд

    private record Pending(UUID id, UUID initiator, UUID target, SocialAction action,
                           String detailId, String detailLabel, int expireTick) {
    }

    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    private static final Random RANDOM = new Random();

    private SocialInteractionService() {
    }

    // ---------------------------------------------------------------- запрос

    public static void handleRequest(ServerPlayerEntity initiator, SocialActionRequestPayload payload) {
        SocialAction action = SocialAction.fromId(payload.actionId());
        if (action == null) {
            return;
        }
        Entity target = initiator.getServerWorld().getEntityById(payload.targetEntityId());
        if (target == null || target == initiator || !target.isAlive()) {
            return;
        }
        if (!(target instanceof NpcEntity) && !(target instanceof ServerPlayerEntity)) {
            return;
        }
        if (initiator.squaredDistanceTo(target) > MAX_DISTANCE * MAX_DISTANCE) {
            initiator.sendMessage(Text.literal("Слишком далеко для общения."), true);
            return;
        }

        String detailId = "";
        String detailLabel = "";
        if (action.requiresDetail()) {
            Profession profession = target instanceof NpcEntity npc ? npc.getProfession() : null;
            Optional<OrderCatalog.Option> option =
                    OrderCatalog.find(profession, NpcLifeMod.getRecipePoolRegistry(), payload.detail());
            if (option.isEmpty()) {
                initiator.sendMessage(Text.literal("Этот предмет нельзя заказать у этого персонажа."), true);
                return;
            }
            detailId = option.get().id();
            detailLabel = option.get().label();
        }

        if (target instanceof NpcEntity npc) {
            resolveForNpc(initiator, npc, action, detailId, detailLabel);
        } else {
            promptPlayer(initiator, (ServerPlayerEntity) target, action, detailId, detailLabel);
        }
    }

    private static void resolveForNpc(ServerPlayerEntity initiator, NpcEntity npc, SocialAction action,
                                      String detailId, String detailLabel) {
        RelationshipState rel = RelationshipState.get(initiator.getServerWorld());
        String npcId = npc.getCharacterId().name();
        boolean enemy = rel.isEnemyBetween(RelationshipState.PLAYER_ACTOR_ID, npcId);
        boolean close = rel.isCloseBetween(RelationshipState.PLAYER_ACTOR_ID, npcId);
        boolean friend = rel.getOrCreate(npcId, RelationshipState.PLAYER_ACTOR_ID).isFriend();
        boolean inRelationship = rel.getOrCreate(npcId, RelationshipState.PLAYER_ACTOR_ID).isInRelationship();

        boolean accepted = SocialDecision.decide(action, enemy, friend, close, inRelationship, RANDOM);

        npc.getMemoryLog().recordSocialInteraction(initiator.getName().getString(), describe(action, detailLabel),
                accepted, npc.getWorld().getTime());

        ServerPlayNetworking.send(initiator, new SocialResultPayload(
                npc.getCharacterId().displayNameRu(), action.id(), detailLabel, accepted, false));
        onResolved(initiator, npc, action, detailId, accepted);
    }

    private static void promptPlayer(ServerPlayerEntity initiator, ServerPlayerEntity target, SocialAction action,
                                     String detailId, String detailLabel) {
        for (Pending p : PENDING.values()) {
            if (p.initiator.equals(initiator.getUuid())) {
                initiator.sendMessage(Text.literal("Дождитесь ответа на предыдущий запрос."), true);
                return;
            }
            if (p.target.equals(target.getUuid())) {
                initiator.sendMessage(Text.literal(target.getName().getString() + " сейчас отвечает на другой запрос."), true);
                return;
            }
        }
        UUID id = UUID.randomUUID();
        int expire = initiator.server.getTicks() + PROMPT_TIMEOUT_TICKS;
        PENDING.put(id, new Pending(id, initiator.getUuid(), target.getUuid(), action, detailId, detailLabel, expire));
        ServerPlayNetworking.send(target, new SocialPromptPayload(id, initiator.getName().getString(), action.id(), detailLabel));
        initiator.sendMessage(Text.literal("Запрос отправлен: " + target.getName().getString()), true);
    }

    // ---------------------------------------------------------------- ответ игрока

    public static void handleResponse(ServerPlayerEntity responder, SocialResponsePayload payload) {
        Pending pending = PENDING.get(payload.requestId());
        if (pending == null) {
            responder.sendMessage(Text.literal("Запрос уже неактуален."), true);
            return;
        }
        if (!pending.target.equals(responder.getUuid())) {
            return; // чужой запрос — игнорируем
        }
        PENDING.remove(pending.id);
        ServerPlayerEntity initiator = responder.server.getPlayerManager().getPlayer(pending.initiator);
        if (initiator == null) {
            return;
        }
        ServerPlayNetworking.send(initiator, new SocialResultPayload(
                responder.getName().getString(), pending.action.id(), pending.detailLabel, payload.accept(), false));
        responder.sendMessage(Text.literal(payload.accept() ? "Вы согласились." : "Вы отказали."), true);
        onResolved(initiator, responder, pending.action, pending.detailId, payload.accept());
    }

    // ---------------------------------------------------------------- таймаут / отключение

    public static void tick(MinecraftServer server) {
        if (PENDING.isEmpty() || server.getTicks() % 20 != 0) {
            return;
        }
        Iterator<Pending> it = PENDING.values().iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            if (server.getTicks() < p.expireTick) {
                continue;
            }
            it.remove();
            ServerPlayerEntity initiator = server.getPlayerManager().getPlayer(p.initiator);
            ServerPlayerEntity target = server.getPlayerManager().getPlayer(p.target);
            if (initiator != null) {
                String name = target != null ? target.getName().getString() : "Игрок";
                ServerPlayNetworking.send(initiator, new SocialResultPayload(
                        name, p.action.id(), p.detailLabel, false, true));
            }
        }
    }

    public static void onDisconnect(ServerPlayerEntity player) {
        List<Pending> affected = new ArrayList<>();
        for (Pending p : PENDING.values()) {
            if (p.initiator.equals(player.getUuid()) || p.target.equals(player.getUuid())) {
                affected.add(p);
            }
        }
        for (Pending p : affected) {
            PENDING.remove(p.id);
            if (p.target.equals(player.getUuid())) {
                ServerPlayerEntity initiator = player.server.getPlayerManager().getPlayer(p.initiator);
                if (initiator != null) {
                    ServerPlayNetworking.send(initiator, new SocialResultPayload(
                            player.getName().getString(), p.action.id(), p.detailLabel, false, true));
                }
            }
        }
    }

    // ---------------------------------------------------------------- расширение

    /**
     * Точка подключения реального исполнения действий. СЕЙЧАС НИЧЕГО НЕ ДЕЛАЕТ — по ТЗ все
     * кнопки пока UI-заглушки (никаких предметов, крафта, одежды, душа, туалета).
     */
    private static void onResolved(ServerPlayerEntity initiator, Entity target, SocialAction action,
                                   String detailId, boolean accepted) {
        // TODO(следующий этап): диспетчер реального исполнения по action (+ detailId для ORDER_ITEM).
    }

    static String describe(SocialAction action, String detailLabel) {
        return detailLabel == null || detailLabel.isEmpty()
                ? action.labelRu()
                : action.labelRu() + ": " + detailLabel;
    }

    static int pendingCount() {
        return PENDING.size();
    }
}
