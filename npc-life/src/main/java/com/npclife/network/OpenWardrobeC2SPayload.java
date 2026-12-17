package com.npclife.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenWardrobeC2SPayload(int entityId) implements CustomPayload {
    public static final CustomPayload.Id<OpenWardrobeC2SPayload> ID =
            new CustomPayload.Id<>(Identifier.of("npclife", "open_wardrobe"));

    public static final PacketCodec<RegistryByteBuf, OpenWardrobeC2SPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT,
            OpenWardrobeC2SPayload::entityId,
            OpenWardrobeC2SPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
