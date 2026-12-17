package com.npclife.screen;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModScreenHandlers {
    public static final ScreenHandlerType<WardrobeScreenHandler> WARDROBE = Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of("npclife", "wardrobe"),
            new ExtendedScreenHandlerType<>(WardrobeScreenHandler::new, WardrobeOpenData.PACKET_CODEC)
    );

    private ModScreenHandlers() {}

    public static void register() {}
}
