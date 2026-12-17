package com.npclife.social.interaction;

import com.npclife.entity.NpcEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Регистрация пакетов, приёмников и событий социальной системы (общая для клиента и сервера).
 */
public final class SocialNetworking {
    private SocialNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(SocialActionRequestPayload.ID, SocialActionRequestPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SocialResponsePayload.ID, SocialResponsePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(HitReactionChoicePayload.ID, HitReactionChoicePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(OpenNpcInventoryPayload.ID, OpenNpcInventoryPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SocialPromptPayload.ID, SocialPromptPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SocialResultPayload.ID, SocialResultPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(HitReactionPromptPayload.ID, HitReactionPromptPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SocialActionRequestPayload.ID, (payload, context) ->
                context.server().execute(() -> SocialInteractionService.handleRequest(context.player(), payload)));

        ServerPlayNetworking.registerGlobalReceiver(SocialResponsePayload.ID, (payload, context) ->
                context.server().execute(() -> SocialInteractionService.handleResponse(context.player(), payload)));

        ServerPlayNetworking.registerGlobalReceiver(HitReactionChoicePayload.ID, (payload, context) ->
                context.server().execute(() -> HitReactionService.handleChoice(context.player(), payload)));

        ServerPlayNetworking.registerGlobalReceiver(OpenNpcInventoryPayload.ID, (payload, context) ->
                context.server().execute(() -> openNpcInventory(context.player(), payload.entityId())));

        ServerLivingEntityEvents.AFTER_DAMAGE.register(HitReactionService::onAfterDamage);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            SocialInteractionService.tick(server);
            HitReactionService.tick(server);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            SocialInteractionService.onDisconnect(handler.player);
            HitReactionService.onDisconnect(handler.player);
        });
    }

    private static void openNpcInventory(ServerPlayerEntity player, int entityId) {
        Entity entity = player.getServerWorld().getEntityById(entityId);
        if (entity instanceof NpcEntity npc && npc.isAlive()
                && player.squaredDistanceTo(npc) <= SocialInteractionService.MAX_DISTANCE * SocialInteractionService.MAX_DISTANCE) {
            npc.openInventoryFor(player);
        } else {
            player.sendMessage(Text.literal("Слишком далеко, чтобы открыть инвентарь."), true);
        }
    }
}
