package com.npclife.world;

import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

/**
 * Centralized dimension guard ensuring NPC Life systems and player crafting restrictions
 * run strictly in minecraft:overworld while leaving Nether and End untouched.
 */
public final class NpcLifeDimensionGuard {
    public static final RegistryKey<World> ACTIVE_DIMENSION = World.OVERWORLD;

    private NpcLifeDimensionGuard() {
    }

    public static boolean isNpcLifeActive(World world) {
        return world != null && isOverworld(world.getRegistryKey());
    }

    public static boolean isOverworld(RegistryKey<World> dimensionKey) {
        return dimensionKey != null && ACTIVE_DIMENSION.equals(dimensionKey);
    }
}
