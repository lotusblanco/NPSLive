package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/** C2S: выбор реакции на удар (true = 2. Дать сдачи, false = 1. Обидеться). */
public record HitReactionChoicePayload(UUID reactionId, boolean retaliate) implements CustomPayload {
    public static final Id<HitReactionChoicePayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "hit_reaction_choice"));

    public static final PacketCodec<RegistryByteBuf, HitReactionChoicePayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, HitReactionChoicePayload::reactionId,
            PacketCodecs.BOOL, HitReactionChoicePayload::retaliate,
            HitReactionChoicePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
