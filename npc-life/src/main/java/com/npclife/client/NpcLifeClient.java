package com.npclife.client;

import com.npclife.entity.ModNpcEntities;
import com.npclife.needs.NeedsSyncPayload;
import com.npclife.social.RelationshipSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint for NPC Life (HUD needs & attitude bar, Relationship UI on P, 3D outfit layers).
 */
public class NpcLifeClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("npclife-client");
    private static KeyBinding relationshipsKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("NPC Life client initialized.");

        EntityRendererRegistry.register(ModNpcEntities.NPC_ENTITY, NpcEntityRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(NeedsSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> ClientNeedsState.update(payload)));

        ClientPlayNetworking.registerGlobalReceiver(RelationshipSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    ClientRelationshipState.update(payload.entries());
                    if (context.client().currentScreen instanceof RelationshipScreen screen) {
                        screen.init(context.client(), screen.width, screen.height);
                    }
                }));

        relationshipsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.npclife.relationships",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "category.npclife"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (relationshipsKey.wasPressed()) {
                if (client.currentScreen == null && client.player != null) {
                    client.setScreen(new RelationshipScreen());
                }
            }
        });

        SocialClientNetworking.register();

        NeedsHudOverlay.register();
    }
}
