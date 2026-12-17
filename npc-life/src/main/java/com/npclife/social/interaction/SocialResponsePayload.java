package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/** C2S: целевой игрок ответил на запрос (true = 1. Согласиться, false = 2. Отказать). */
public record SocialResponsePayload(UUID requestId, boolean accept) implements CustomPayload {
    public static final Id<SocialResponsePayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "social_response"));

    public static final PacketCodec<RegistryByteBuf, SocialResponsePayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, SocialResponsePayload::requestId,
            PacketCodecs.BOOL, SocialResponsePayload::accept,
            SocialResponsePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
