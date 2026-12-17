package com.npclife.world;

import com.npclife.NpcLifeMod;
import com.npclife.needs.PlayerNeedsState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Coordinates Fabric server/world lifecycle and tick hooks for NPC Life.
 * Future NPC subsystems attach here and only run when Overworld is loaded.
 */
public final class NpcLifeLifecycle {
    private static final AtomicBoolean SERVER_RUNNING = new AtomicBoolean(false);
    private static final AtomicBoolean OVERWORLD_LOADED = new AtomicBoolean(false);
    private static final AtomicLong OVERWORLD_TICK_COUNT = new AtomicLong(0L);
    private static final Set<RegistryKey<World>> LOADED_DIMENSIONS = ConcurrentHashMap.newKeySet();

    private NpcLifeLifecycle() {
    }

    public static void registerFabricEvents() {
        ServerLifecycleEvents.SERVER_STARTED.register(NpcLifeLifecycle::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(NpcLifeLifecycle::onServerStopping);
        ServerWorldEvents.LOAD.register(NpcLifeLifecycle::onWorldLoad);
        ServerWorldEvents.UNLOAD.register(NpcLifeLifecycle::onWorldUnload);
        ServerTickEvents.END_WORLD_TICK.register(NpcLifeLifecycle::onEndWorldTick);
    }

    static void onServerStarted(MinecraftServer server) {
        SERVER_RUNNING.set(true);
        NpcLifeMod.LOGGER.info("NPC Life server lifecycle started.");
    }

    static void onServerStopping(MinecraftServer server) {
        SERVER_RUNNING.set(false);
        OVERWORLD_LOADED.set(false);
        LOADED_DIMENSIONS.clear();
        if (NpcLifeMod.getLlmGateway() != null) {
            NpcLifeMod.getLlmGateway().close();
        }
        NpcLifeMod.LOGGER.info("NPC Life server lifecycle stopped.");
    }

    static void onWorldLoad(MinecraftServer server, ServerWorld world) {
        RegistryKey<World> key = world.getRegistryKey();
        LOADED_DIMENSIONS.add(key);
        if (NpcLifeDimensionGuard.isOverworld(key)) {
            OVERWORLD_LOADED.set(true);
            NpcLifeMod.LOGGER.info("NPC Life Overworld context loaded.");
        } else {
            NpcLifeMod.LOGGER.debug("NPC Life inactive in non-Overworld dimension: {}", key.getValue());
        }
    }

    static void onWorldUnload(MinecraftServer server, ServerWorld world) {
        RegistryKey<World> key = world.getRegistryKey();
        LOADED_DIMENSIONS.remove(key);
        if (NpcLifeDimensionGuard.isOverworld(key)) {
            OVERWORLD_LOADED.set(false);
            NpcLifeMod.LOGGER.info("NPC Life Overworld context unloaded.");
        }
    }

    static void onEndWorldTick(ServerWorld world) {
        if (!NpcLifeDimensionGuard.isNpcLifeActive(world)) {
            return;
        }
        long tick = OVERWORLD_TICK_COUNT.incrementAndGet();

        SettlementState state = SettlementState.get(world);
        if (!state.isSpawned()) {
            int count = SettlementState.spawnMissingResidents(world, world.getSpawnPos());
            NpcLifeMod.LOGGER.info("NPC Life initial settlement spawn completed: {} NPCs spawned at chunk ({}, {}).",
                    count, state.getCenterChunkX(), state.getCenterChunkZ());
        }

        PlayerNeedsState.tickUseTracking(world);
        PlayerNeedsState.tickPlayers(world, tick);
    }

    public static boolean isServerRunning() {
        return SERVER_RUNNING.get();
    }

    public static boolean isOverworldLoaded() {
        return OVERWORLD_LOADED.get();
    }

    public static long getOverworldTickCount() {
        return OVERWORLD_TICK_COUNT.get();
    }

    public static Set<RegistryKey<World>> getLoadedDimensions() {
        return Collections.unmodifiableSet(LOADED_DIMENSIONS);
    }

    public static void resetForTests() {
        SERVER_RUNNING.set(false);
        OVERWORLD_LOADED.set(false);
        OVERWORLD_TICK_COUNT.set(0L);
        LOADED_DIMENSIONS.clear();
    }
}
