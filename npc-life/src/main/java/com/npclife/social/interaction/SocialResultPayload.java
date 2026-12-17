package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** S2C: инициатору показать, как ответил NPC/игрок. */
public record SocialResultPayload(String responderName, String actionId, String detailLabel,
                                  boolean accepted, boolean timedOut) implements CustomPayload {
    public static final Id<SocialResultPayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "social_result"));

    public static final PacketCodec<RegistryByteBuf, SocialResultPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, SocialResultPayload::responderName,
            PacketCodecs.STRING, SocialResultPayload::actionId,
            PacketCodecs.STRING, SocialResultPayload::detailLabel,
            PacketCodecs.BOOL, SocialResultPayload::accepted,
            PacketCodecs.BOOL, SocialResultPayload::timedOut,
            SocialResultPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
