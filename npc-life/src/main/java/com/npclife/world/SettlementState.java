package com.npclife.world;

import com.npclife.core.NpcCharacterId;
import com.npclife.entity.ModNpcEntities;
import com.npclife.entity.NpcEntity;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PersistentState;

import java.util.EnumSet;
import java.util.Set;

/**
 * Сохраняемое состояние поселения для Overworld:
 * хранит общий центральный чанк и флаг первичного спавна 9 стартовых NPC.
 */
public class SettlementState extends PersistentState {
    private static final String STATE_NAME = "npclife_settlement";

    public static final Type<SettlementState> TYPE = new Type<>(
            SettlementState::new,
            SettlementState::fromNbt,
            DataFixTypes.LEVEL
    );

    private boolean spawned;
    private boolean hasCenterChunk;
    private int centerChunkX;
    private int centerChunkZ;

    public SettlementState() {
    }

    public static SettlementState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(TYPE, STATE_NAME);
    }

    public static SettlementState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        SettlementState state = new SettlementState();
        state.spawned = nbt.getBoolean("Spawned");
        state.hasCenterChunk = nbt.getBoolean("HasCenterChunk");
        state.centerChunkX = nbt.getInt("CenterChunkX");
        state.centerChunkZ = nbt.getInt("CenterChunkZ");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putBoolean("Spawned", this.spawned);
        nbt.putBoolean("HasCenterChunk", this.hasCenterChunk);
        nbt.putInt("CenterChunkX", this.centerChunkX);
        nbt.putInt("CenterChunkZ", this.centerChunkZ);
        return nbt;
    }

    public boolean isSpawned() {
        return spawned;
    }

    public boolean hasCenterChunk() {
        return hasCenterChunk;
    }

    public int getCenterChunkX() {
        return centerChunkX;
    }

    public int getCenterChunkZ() {
        return centerChunkZ;
    }

    public void setCenterChunk(int chunkX, int chunkZ) {
        this.centerChunkX = chunkX;
        this.centerChunkZ = chunkZ;
        this.hasCenterChunk = true;
        markDirty();
    }

    /**
     * Спавнит недостающих из 9 канонических NPC в общий центральный чанк поселения.
     * Возвращает количество реально заспавненных NPC.
     */
    public static int spawnMissingResidents(ServerWorld world, BlockPos fallbackOrigin) {
        SettlementState state = get(world);
        if (!state.hasCenterChunk) {
            BlockPos origin = fallbackOrigin != null ? fallbackOrigin : world.getSpawnPos();
            state.setCenterChunk(origin.getX() >> 4, origin.getZ() >> 4);
        }

        BlockPos centerHomePos = new BlockPos((state.centerChunkX << 4) + 8, world.getSpawnPos().getY(), (state.centerChunkZ << 4) + 8);

        Set<NpcCharacterId> existing = EnumSet.noneOf(NpcCharacterId.class);
        for (NpcEntity entity : world.getEntitiesByType(ModNpcEntities.NPC_ENTITY, e -> true)) {
            existing.add(entity.getCharacterId());
        }

        int spawnedCount = 0;
        NpcCharacterId[] all = NpcCharacterId.values();
        for (int i = 0; i < all.length; i++) {
            NpcCharacterId id = all[i];
            if (existing.contains(id)) {
                continue;
            }
            int dx = ((i % 3) - 1) * 3;
            int dz = ((i / 3) - 1) * 3;
            BlockPos pos = findSafeSurfacePos(world, centerHomePos.getX() + dx, centerHomePos.getZ() + dz, centerHomePos);

            NpcEntity npc = NpcEntity.spawn(world, id, pos);
            npc.setHomeChunk(centerHomePos);
            spawnedCount++;
        }

        if (!state.spawned) {
            state.spawned = true;
            state.markDirty();
        }
        return spawnedCount;
    }

    private static BlockPos findSafeSurfacePos(ServerWorld world, int x, int z, BlockPos fallbackCenter) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos candidate = new BlockPos(x, y, z);
        if (world.getFluidState(candidate.down()).isEmpty()) {
            return candidate;
        }
        int fy = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, fallbackCenter.getX(), fallbackCenter.getZ());
        return new BlockPos(fallbackCenter.getX(), fy, fallbackCenter.getZ());
    }
}
