package com.npclife.social;

import com.npclife.core.NpcCharacterId;
import com.npclife.entity.NpcEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Хранилище отношений между игроком и 9 NPC (Друг, Враг, В отношениях, Близкие).
 */
public class RelationshipState extends PersistentState {
    public static final String PLAYER_ACTOR_ID = "PLAYER";
    private static final String STATE_NAME = "npclife_relationships";

    public static final Type<RelationshipState> TYPE = new Type<>(
            RelationshipState::new,
            RelationshipState::fromNbt,
            DataFixTypes.LEVEL
    );

    private final Map<String, RelationshipEntry> entries = new HashMap<>();

    public RelationshipState() {
        ensureDefaults();
    }

    public static RelationshipState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        RelationshipState state = overworld.getPersistentStateManager().getOrCreate(TYPE, STATE_NAME);
        state.ensureDefaults();
        return state;
    }

    public static List<String> allActorIds() {
        List<String> ids = new ArrayList<>();
        ids.add(PLAYER_ACTOR_ID);
        for (NpcCharacterId id : NpcCharacterId.values()) {
            ids.add(id.name());
        }
        return ids;
    }

    public static String actorIdOf(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return PLAYER_ACTOR_ID;
        }
        if (entity instanceof NpcEntity npc) {
            return npc.getCharacterId().name();
        }
        return null;
    }

    private static String key(String fromId, String toId) {
        return fromId + "->" + toId;
    }

    public RelationshipEntry getOrCreate(String fromId, String toId) {
        return entries.computeIfAbsent(key(fromId, toId), k -> new RelationshipEntry());
    }

    public Map<String, RelationshipEntry> getAllEntries() {
        return entries;
    }

    /**
     * В отношениях: только Игрок и Элизабет, что делает их навсегда друзьями.
     */
    public final void ensureDefaults() {
        String elizabeth = NpcCharacterId.ELIZABETH.name();
        RelationshipEntry pToE = getOrCreate(PLAYER_ACTOR_ID, elizabeth);
        pToE.setInRelationship(true);
        pToE.setFriend(true);

        RelationshipEntry eToP = getOrCreate(elizabeth, PLAYER_ACTOR_ID);
        eToP.setInRelationship(true);
        eToP.setFriend(true);
    }

    /**
     * Удар одного персонажа по другому: шкала Враг (0..20) растёт на +1 ТОЛЬКО у жертвы.
     * На 20 у NPC автоматически активируется модификатор "Враг" (у игрока — через кнопку в UI или тоже доступно).
     */
    public void recordHit(MinecraftServer server, String victimId, String attackerId) {
        if (victimId == null || attackerId == null || victimId.equals(attackerId)) {
            return;
        }
        RelationshipEntry victimToAttacker = getOrCreate(victimId, attackerId);
        victimToAttacker.setEnemyScore(victimToAttacker.getEnemyScore() + 1);
        if (!PLAYER_ACTOR_ID.equals(victimId) && victimToAttacker.getEnemyScore() >= 20) {
            victimToAttacker.setEnemy(true);
        }
        markDirty();
        syncAll(server);
    }

    /**
     * Позволяет жертве (в т.ч. игроку) включать или отключать модификатор "Враг" при накопленном 20.
     */
    public void toggleEnemyByVictim(MinecraftServer server, String victimId, String attackerId) {
        if (victimId == null || attackerId == null || victimId.equals(attackerId)) {
            return;
        }
        RelationshipEntry entry = getOrCreate(victimId, attackerId);
        if (entry.getEnemyScore() >= 20) {
            entry.setEnemy(!entry.isEnemy());
            markDirty();
            syncAll(server);
        }
    }

    /**
     * Изменение шкалы "Близкие" (0..20). При взаимном 20 активируется автоматически у обоих.
     */
    public void addCloseScore(MinecraftServer server, String fromId, String toId, int delta) {
        if (fromId == null || toId == null || fromId.equals(toId)) {
            return;
        }
        RelationshipEntry aToB = getOrCreate(fromId, toId);
        RelationshipEntry bToA = getOrCreate(toId, fromId);
        aToB.setCloseScore(aToB.getCloseScore() + delta);
        if (aToB.getCloseScore() >= 20 && bToA.getCloseScore() >= 20) {
            aToB.setClose(true);
            bToA.setClose(true);
        }
        markDirty();
        syncAll(server);
    }

    public boolean isEnemyBetween(String a, String b) {
        if (a == null || b == null || a.equals(b)) {
            return false;
        }
        return getOrCreate(a, b).isEnemy() || getOrCreate(b, a).isEnemy();
    }

    public boolean isCloseBetween(String a, String b) {
        if (a == null || b == null || a.equals(b)) {
            return false;
        }
        return getOrCreate(a, b).isClose() && getOrCreate(b, a).isClose();
    }

    public void syncTo(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new RelationshipSyncPayload(entries));
    }

    public void syncAll(MinecraftServer server) {
        RelationshipSyncPayload payload = new RelationshipSyncPayload(entries);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void registerEvents() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            RelationshipState state = get(server.getOverworld());
            state.syncTo(handler.player);
        });
    }

    public static RelationshipState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        RelationshipState state = new RelationshipState();
        NbtCompound mapNbt = nbt.getCompound("Entries");
        for (String key : mapNbt.getKeys()) {
            state.entries.put(key, RelationshipEntry.fromNbt(mapNbt.getCompound(key)));
        }
        state.ensureDefaults();
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound mapNbt = new NbtCompound();
        for (Map.Entry<String, RelationshipEntry> entry : entries.entrySet()) {
            mapNbt.put(entry.getKey(), entry.getValue().toNbt());
        }
        nbt.put("Entries", mapNbt);
        return nbt;
    }
}
