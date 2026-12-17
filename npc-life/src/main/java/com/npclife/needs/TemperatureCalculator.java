package com.npclife.needs;

import com.npclife.registry.NpcLifeBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * Рассчитывает температурный баланс (-10..+10), где 0 = голый вне помещения в умеренную погоду.
 * Учитывает: здание (+2.0), воду (-2.0), погоду/время/биом, очаги/лёд рядом и тепло от одежды.
 */
public final class TemperatureCalculator {
    public static final float MIN_TEMP = -10.0F;
    public static final float MAX_TEMP = 10.0F;
    public static final float BUILDING_WARMTH_BONUS = 2.0F;
    public static final float WATER_COLD_PENALTY = -2.0F;

    private TemperatureCalculator() {
    }

    public static float computeEnvironmentTemperature(LivingEntity entity) {
        World world = entity.getWorld();
        BlockPos pos = entity.getBlockPos();

        // База 0.0F — голый вне помещения при умеренном биоме (~0.8) днём без дождя
        float biomeTemp = world.getBiome(pos).value().getTemperature();
        float envTemp = (biomeTemp - 0.8F) * 4.5F;

        // Время суток (ночью холоднее, днём на солнце чуть теплее)
        long timeOfDay = world.getTimeOfDay() % 24000L;
        if (timeOfDay >= 13000L && timeOfDay <= 23000L) {
            envTemp -= 2.0F;
        } else if (world.isSkyVisible(pos) && !world.isRaining()) {
            envTemp += 0.8F;
        }

        // Дождь под открытым небом охлаждает
        if (world.isRaining() && world.isSkyVisible(pos)) {
            envTemp -= 1.5F;
        }

        // Нахождение в здании добавляет +2 ед. тепла и защищает от ветра/дождя
        if (isInsideBuilding(world, pos)) {
            envTemp += BUILDING_WARMTH_BONUS;
        }

        // Нахождение в воде отнимает 2 ед. тепла, пока персонаж в ней
        if (entity.isTouchingWater()) {
            envTemp += WATER_COLD_PENALTY;
        }

        // Ближайшие источники тепла или холода (в радиусе 4 блоков)
        envTemp += scanNearbyHeatCold(world, pos);
        return envTemp;
    }

    public static float computeTargetTemperature(LivingEntity entity) {
        float envTemp = computeEnvironmentTemperature(entity);
        // Тепло от надетой одежды добавляется к 0 (согревает в холод и может перегревать в жару)
        envTemp += ClothingWarmthRegistry.computeWornWarmth(entity);
        return MathHelper.clamp(envTemp, MIN_TEMP, MAX_TEMP);
    }

    /**
     * Определяет, находится ли сущность внутри здания:
     * есть крыша над головой (в пределах 8 блоков) и стены минимум с 3 из 4 сторон (в радиусе 6 блоков).
     */
    public static boolean isInsideBuilding(World world, BlockPos pos) {
        boolean hasRoof = false;
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int dy = 2; dy <= 8; dy++) {
            cursor.set(pos.getX(), pos.getY() + dy, pos.getZ());
            BlockState state = world.getBlockState(cursor);
            if (!state.isAir() && state.isOpaque()) {
                hasRoof = true;
                break;
            }
        }
        if (!hasRoof && world.isSkyVisible(pos)) {
            return false;
        }
        if (!hasRoof) {
            // Небо перекрыто чем-то выше 8 блоков (например, высокий потолок)
            hasRoof = true;
        }

        int wallSides = 0;
        Direction[] horizontals = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        for (Direction dir : horizontals) {
            for (int dist = 1; dist <= 6; dist++) {
                cursor.set(pos.getX() + dir.getOffsetX() * dist, pos.getY() + 1, pos.getZ() + dir.getOffsetZ() * dist);
                BlockState state = world.getBlockState(cursor);
                if (!state.isAir() && state.isOpaque()) {
                    wallSides++;
                    break;
                }
            }
        }
        return wallSides >= 3;
    }

    private static float scanNearbyHeatCold(World world, BlockPos center) {
        float delta = 0.0F;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    mutable.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockState state = world.getBlockState(mutable);
                    Block block = state.getBlock();
                    if (block == NpcLifeBlocks.DOM_008_HOME_HEARTH
                            || block == Blocks.CAMPFIRE
                            || block == Blocks.SOUL_CAMPFIRE
                            || block == Blocks.FURNACE
                            || block == Blocks.BLAST_FURNACE
                            || block == Blocks.SMOKER
                            || block == Blocks.FIRE
                            || block == Blocks.LAVA) {
                        delta += 1.2F;
                    } else if (block == NpcLifeBlocks.DOM_033_ICEBOX
                            || block == Blocks.ICE
                            || block == Blocks.PACKED_ICE
                            || block == Blocks.BLUE_ICE
                            || block == Blocks.SNOW_BLOCK) {
                        delta -= 0.8F;
                    }
                }
            }
        }
        return MathHelper.clamp(delta, -3.0F, 4.0F);
    }
}
