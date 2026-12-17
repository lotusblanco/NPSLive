package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** C2S: игрок выбрал действие в социальном меню. {@code detail} — id предмета для заказа (иначе пусто). */
public record SocialActionRequestPayload(int targetEntityId, String actionId, String detail) implements CustomPayload {
    public static final Id<SocialActionRequestPayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "social_action_request"));

    public static final PacketCodec<RegistryByteBuf, SocialActionRequestPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, SocialActionRequestPayload::targetEntityId,
            PacketCodecs.STRING, SocialActionRequestPayload::actionId,
            PacketCodecs.STRING, SocialActionRequestPayload::detail,
            SocialActionRequestPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
