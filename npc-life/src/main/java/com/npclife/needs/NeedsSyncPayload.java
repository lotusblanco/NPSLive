package com.npclife.needs;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Сетевой пакет для синхронизации 4 шкал потребностей игрока с клиентом (HUD).
 */
public record NeedsSyncPayload(float thirst, float bladder, float hygiene, float temperature) implements CustomPayload {
    public static final CustomPayload.Id<NeedsSyncPayload> ID =
            new CustomPayload.Id<>(Identifier.of(NpcLifeMod.MOD_ID, "needs_sync"));

    public static final PacketCodec<RegistryByteBuf, NeedsSyncPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT, NeedsSyncPayload::thirst,
            PacketCodecs.FLOAT, NeedsSyncPayload::bladder,
            PacketCodecs.FLOAT, NeedsSyncPayload::hygiene,
            PacketCodecs.FLOAT, NeedsSyncPayload::temperature,
            NeedsSyncPayload::new
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
