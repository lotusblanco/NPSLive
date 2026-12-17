package com.npclife.social;

import com.npclife.NpcLifeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Пакет синхронизации таблицы отношений S2C.
 */
public record RelationshipSyncPayload(Map<String, RelationshipEntry> entries) implements CustomPayload {
    public static final Id<RelationshipSyncPayload> ID =
            new Id<>(Identifier.of(NpcLifeMod.MOD_ID, "relationship_sync"));

    public static final PacketCodec<RegistryByteBuf, RelationshipSyncPayload> CODEC =
            PacketCodec.of(RelationshipSyncPayload::write, RelationshipSyncPayload::read);

    private static void write(RelationshipSyncPayload payload, RegistryByteBuf buf) {
        buf.writeVarInt(payload.entries.size());
        for (Map.Entry<String, RelationshipEntry> e : payload.entries.entrySet()) {
            buf.writeString(e.getKey());
            e.getValue().writePacket(buf);
        }
    }

    private static RelationshipSyncPayload read(RegistryByteBuf buf) {
        int size = buf.readVarInt();
        Map<String, RelationshipEntry> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            String key = buf.readString();
            RelationshipEntry entry = RelationshipEntry.readPacket(buf);
            map.put(key, entry);
        }
        return new RelationshipSyncPayload(map);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
