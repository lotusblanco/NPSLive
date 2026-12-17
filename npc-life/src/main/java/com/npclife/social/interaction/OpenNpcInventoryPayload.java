package com.npclife.social.interaction;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** C2S: кнопка «Открыть инвентарь» в социальном меню (работает как раньше ПКМ по NPC). */
public record OpenNpcInventoryPayload(int entityId) implements CustomPayload {
    public static final Id<OpenNpcInventoryPayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "open_npc_inventory"));

    public static final PacketCodec<RegistryByteBuf, OpenNpcInventoryPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, OpenNpcInventoryPayload::entityId,
            OpenNpcInventoryPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
