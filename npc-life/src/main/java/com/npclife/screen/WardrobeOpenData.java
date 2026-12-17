package com.npclife.screen;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record WardrobeOpenData(int entityId) {
    public static final PacketCodec<RegistryByteBuf, WardrobeOpenData> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT,
            WardrobeOpenData::entityId,
            WardrobeOpenData::new
    );
}
