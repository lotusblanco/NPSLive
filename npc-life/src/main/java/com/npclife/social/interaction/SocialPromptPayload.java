package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/** S2C: целевому игроку показать окно «1. Согласиться / 2. Отказать». */
public record SocialPromptPayload(UUID requestId, String initiatorName, String actionId, String detailLabel)
        implements CustomPayload {
    public static final Id<SocialPromptPayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "social_prompt"));

    public static final PacketCodec<RegistryByteBuf, SocialPromptPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, SocialPromptPayload::requestId,
            PacketCodecs.STRING, SocialPromptPayload::initiatorName,
            PacketCodecs.STRING, SocialPromptPayload::actionId,
            PacketCodecs.STRING, SocialPromptPayload::detailLabel,
            SocialPromptPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
