package com.npclife.client;

import com.npclife.entity.NpcEntity;
import com.npclife.social.interaction.HitReactionPromptPayload;
import com.npclife.social.interaction.SocialAction;
import com.npclife.social.interaction.SocialPromptPayload;
import com.npclife.social.interaction.SocialResultPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

/** Клиентская часть социальной системы: открытие меню по Shift+ПКМ и приём пакетов. */
public final class SocialClientNetworking {
    private SocialClientNetworking() {
    }

    public static void register() {
        // Shift + ПКМ по NPC или другому игроку -> социальное меню
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient || hand != Hand.MAIN_HAND || !player.isSneaking() || player.isSpectator()) {
                return ActionResult.PASS;
            }
            boolean validTarget = entity instanceof NpcEntity || (entity instanceof PlayerEntity other && other != player);
            if (!validTarget) {
                return ActionResult.PASS;
            }
            MinecraftClient.getInstance().setScreen(new SocialMenuScreen(entity));
            return ActionResult.SUCCESS;
        });

        ClientPlayNetworking.registerGlobalReceiver(SocialPromptPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    SocialAction action = SocialAction.fromId(payload.actionId());
                    if (action != null) {
                        context.client().setScreen(new SocialPromptScreen(
                                payload.requestId(), payload.initiatorName(), action, payload.detailLabel()));
                    }
                }));

        ClientPlayNetworking.registerGlobalReceiver(SocialResultPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    SocialAction action = SocialAction.fromId(payload.actionId());
                    if (action != null) {
                        context.client().setScreen(new SocialResultScreen(
                                payload.responderName(), action, payload.detailLabel(),
                                payload.accepted(), payload.timedOut()));
                    }
                }));

        ClientPlayNetworking.registerGlobalReceiver(HitReactionPromptPayload.ID, (payload, context) ->
                context.client().execute(() ->
                        context.client().setScreen(new HitReactionScreen(payload.reactionId(), payload.attackerName()))));
    }
}
