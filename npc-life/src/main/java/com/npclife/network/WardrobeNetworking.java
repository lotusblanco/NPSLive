package com.npclife.network;

import com.npclife.screen.WardrobeOpenData;
import com.npclife.screen.WardrobeScreenHandler;
import com.npclife.wardrobe.WardrobeHolder;
import com.npclife.wardrobe.WardrobeInventory;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class WardrobeNetworking {
    private WardrobeNetworking() {}

    public static void registerServer() {
        PayloadTypeRegistry.playC2S().register(OpenWardrobeC2SPayload.ID, OpenWardrobeC2SPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(OpenWardrobeC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> openWardrobeFor(player, payload.entityId()));
        });
    }

    public static void openWardrobeFor(ServerPlayerEntity player, int entityId) {
        final WardrobeInventory targetWardrobe;
        final Text title;

        if (entityId < 0) {
            if (!(player instanceof WardrobeHolder holder)) return;
            targetWardrobe = holder.npclife$getWardrobe();
            title = Text.literal("Гардероб игрока");
        } else {
            Entity entity = player.getWorld().getEntityById(entityId);
            if (!(entity instanceof WardrobeHolder holder) || entity.distanceTo(player) > 8.0f) return;
            targetWardrobe = holder.npclife$getWardrobe();
            title = Text.literal("Одежда: ").append(entity.getDisplayName());
        }

        player.openHandledScreen(new ExtendedScreenHandlerFactory<WardrobeOpenData>() {
            @Override
            public WardrobeOpenData getScreenOpeningData(ServerPlayerEntity p) {
                return new WardrobeOpenData(entityId);
            }

            @Override
            public Text getDisplayName() {
                return title;
            }

            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity p) {
                return new WardrobeScreenHandler(syncId, inv, targetWardrobe, entityId);
            }
        });
    }
}
