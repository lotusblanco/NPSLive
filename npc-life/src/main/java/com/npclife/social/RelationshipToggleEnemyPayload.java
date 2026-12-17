package com.npclife.social;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Пакет C2S для включения/отключения модификатора "Враг" жертвой при достижении 20.
 */
public record RelationshipToggleEnemyPayload(String attackerId) implements CustomPayload {
    public static final Id<RelationshipToggleEnemyPayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "relationship_toggle_enemy"));

    public static final PacketCodec<RegistryByteBuf, RelationshipToggleEnemyPayload> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeString(payload.attackerId),
                    buf -> new RelationshipToggleEnemyPayload(buf.readString())
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
