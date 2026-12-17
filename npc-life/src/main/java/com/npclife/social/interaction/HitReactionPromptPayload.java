package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/** S2C: игрока ударили — показать компактное окно «1. Обидеться / 2. Дать сдачи». */
public record HitReactionPromptPayload(UUID reactionId, String attackerName) implements CustomPayload {
    public static final Id<HitReactionPromptPayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "hit_reaction_prompt"));

    public static final PacketCodec<RegistryByteBuf, HitReactionPromptPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, HitReactionPromptPayload::reactionId,
            PacketCodecs.STRING, HitReactionPromptPayload::attackerName,
            HitReactionPromptPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
