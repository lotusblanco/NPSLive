package com.npclife.needs;

import com.npclife.registry.NpcLifeBlocks;
import com.npclife.registry.NpcLifeItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.RaycastContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Хранение, тик, эффекты и взаимодействия для 4 шкал потребностей игрока.
 */
public class PlayerNeedsState extends PersistentState {
    private static final String STATE_NAME = "npclife_player_needs";

    public static final Type<PlayerNeedsState> TYPE = new Type<>(
            PlayerNeedsState::new,
            PlayerNeedsState::fromNbt,
            DataFixTypes.LEVEL
    );

    private record ActiveUseSnapshot(Item item, int remainingTicks) {
    }

    private static final Map<UUID, ActiveUseSnapshot> ACTIVE_USES = new HashMap<>();

    private final Map<UUID, NeedsData> playerNeeds = new HashMap<>();

    public PlayerNeedsState() {
    }

    public static PlayerNeedsState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, STATE_NAME);
    }

    public NeedsData getOrCreate(UUID playerId) {
        return playerNeeds.computeIfAbsent(playerId, id -> new NeedsData());
    }

    public static PlayerNeedsState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        PlayerNeedsState state = new PlayerNeedsState();
        NbtCompound playersNbt = nbt.getCompound("Players");
        for (String key : playersNbt.getKeys()) {
            try {
                UUID uuid = UUID.fromString(key);
                NeedsData data = new NeedsData();
                data.readNbt(playersNbt.getCompound(key));
                state.playerNeeds.put(uuid, data);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound playersNbt = new NbtCompound();
        for (Map.Entry<UUID, NeedsData> entry : playerNeeds.entrySet()) {
            NbtCompound entryNbt = new NbtCompound();
            entry.getValue().writeNbt(entryNbt);
            playersNbt.put(entry.getKey().toString(), entryNbt);
        }
        nbt.put("Players", playersNbt);
        return nbt;
    }

    public static void registerEvents() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient || hand != Hand.MAIN_HAND || !(player instanceof ServerPlayerEntity serverPlayer)) {
                return ActionResult.PASS;
            }

            BlockPos pos = hitResult.getBlockPos();
            Block block = world.getBlockState(pos).getBlock();
            PlayerNeedsState state = get((ServerWorld) world);
            NeedsData data = state.getOrCreate(serverPlayer.getUuid());

            if (block == NpcLifeItems.NEW_052_TOILET) {
                data.setBladder(0.0F);
                state.markDirty();
                sync(serverPlayer, data);
                serverPlayer.sendMessage(Text.literal("Нужда справлена"), true);
                return ActionResult.SUCCESS;
            }

            if (block == NpcLifeItems.NEW_053_SHOWER
                    || block == NpcLifeBlocks.DOM_011_WASHBASIN
                    || block == NpcLifeBlocks.DOM_016_WASH_TUB) {
                String heldPath = Registries.ITEM.getId(serverPlayer.getMainHandStack().getItem()).getPath();
                float bonus = "soap".equals(heldPath) ? 100.0F : 85.0F;
                data.setHygiene(Math.max(data.getHygiene(), bonus));
                state.markDirty();
                sync(serverPlayer, data);
                serverPlayer.sendMessage(Text.literal("Вы помылись"), true);
                return ActionResult.SUCCESS;
            }

            if (block == NpcLifeBlocks.DOM_009_WATER_BARREL
                    || block == NpcLifeBlocks.DOM_014_RIVER_WATER_DOCK
                    || block == NpcLifeBlocks.DOM_032_BEVERAGE_KEG) {
                data.addThirst(40.0F);
                data.addBladder(12.0F);
                state.markDirty();
                sync(serverPlayer, data);
                serverPlayer.sendMessage(Text.literal("Жажда утолена"), true);
                return ActionResult.SUCCESS;
            }

            // Питьё из реки/воды пустой рукой
            if (serverPlayer.getMainHandStack().isEmpty()) {
                BlockHitResult fluidHit = world.raycast(new RaycastContext(
                        serverPlayer.getEyePos(),
                        serverPlayer.getEyePos().add(serverPlayer.getRotationVec(1.0F).multiply(4.5D)),
                        RaycastContext.ShapeType.OUTLINE,
                        RaycastContext.FluidHandling.SOURCE_ONLY,
                        serverPlayer
                ));
                if (fluidHit.getType() == HitResult.Type.BLOCK
                        && world.getFluidState(fluidHit.getBlockPos()).isOf(Fluids.WATER)) {
                    data.addThirst(25.0F);
                    data.addBladder(10.0F);
                    state.markDirty();
                    sync(serverPlayer, data);
                    serverPlayer.sendMessage(Text.literal("Вы попили воды из водоёма"), true);
                    return ActionResult.SUCCESS;
                }
            }

            return ActionResult.PASS;
        });
    }

    /**
     * Отслеживает завершение питья/еды ванильных напитков и сочной еды каждый серверный тик.
     */
    public static void tickUseTracking(ServerWorld world) {
        PlayerNeedsState state = get(world);
        for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();
            if (player.isUsingItem()) {
                ItemStack active = player.getActiveItem();
                if (!active.isEmpty()) {
                    ACTIVE_USES.put(id, new ActiveUseSnapshot(active.getItem(), player.getItemUseTimeLeft()));
                }
            } else {
                ActiveUseSnapshot prev = ACTIVE_USES.remove(id);
                if (prev != null && prev.remainingTicks() <= 2) {
                    applyConsumedItem(player, state, prev.item());
                }
            }
        }
    }

    private static void applyConsumedItem(ServerPlayerEntity player, PlayerNeedsState state, Item item) {
        float thirstGain = 0.0F;
        float bladderGain = 0.0F;

        if (item == Items.POTION) {
            thirstGain = 35.0F;
            bladderGain = 12.0F;
        } else if (item == Items.MILK_BUCKET) {
            thirstGain = 40.0F;
            bladderGain = 15.0F;
        } else if (item == Items.MUSHROOM_STEW || item == Items.RABBIT_STEW
                || item == Items.BEETROOT_SOUP || item == Items.SUSPICIOUS_STEW) {
            thirstGain = 22.0F;
            bladderGain = 8.0F;
        } else if (item == Items.MELON_SLICE) {
            thirstGain = 15.0F;
            bladderGain = 5.0F;
        } else if (item == Items.SWEET_BERRIES || item == Items.GLOW_BERRIES || item == Items.APPLE) {
            thirstGain = 10.0F;
            bladderGain = 3.0F;
        } else if (item == Items.HONEY_BOTTLE) {
            thirstGain = 12.0F;
            bladderGain = 4.0F;
        }

        if (thirstGain > 0.0F) {
            NeedsData data = state.getOrCreate(player.getUuid());
            data.addThirst(thirstGain);
            data.addBladder(bladderGain);
            state.markDirty();
            sync(player, data);
        }
    }

    public static void tickPlayers(ServerWorld world, long tickCount) {
        if (tickCount % 20L != 0L) {
            return;
        }
        PlayerNeedsState state = get(world);
        for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
            NeedsData data = state.getOrCreate(player.getUuid());
            float targetTemp = TemperatureCalculator.computeTargetTemperature(player);
            boolean movingFast = player.isSprinting();
            boolean inWater = player.isTouchingWater();
            boolean inRain = player.getWorld().hasRain(player.getBlockPos());

            data.tickSecond(targetTemp, movingFast, inWater, inRain);
            applyGameplayEffects(player, data);
            sync(player, data);
        }
        state.markDirty();
    }

    private static void applyGameplayEffects(ServerPlayerEntity player, NeedsData data) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        if (data.getThirst() <= 15.0F) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 45, 0, true, false));
            if (data.getThirst() <= 0.5F) {
                player.damage(player.getDamageSources().dryOut(), 1.0F);
            }
        }
        if (data.getBladder() >= 90.0F) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 45, 0, true, false));
        }
        if (data.getHygiene() <= 15.0F) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 45, 0, true, false));
        }
        float temp = data.getTemperature();
        if (temp <= -6.5F) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 45, 0, true, false));
            player.setFrozenTicks(Math.max(player.getFrozenTicks(), 40));
            if (temp <= -9.5F && (player.getWorld().getTime() % 60L) < 20L) {
                player.damage(player.getDamageSources().freeze(), 1.0F);
            }
        } else if (temp >= 6.5F) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 45, 0, true, false));
            if (temp >= 9.5F && (player.getWorld().getTime() % 60L) < 20L) {
                player.damage(player.getDamageSources().onFire(), 1.0F);
            }
        }
    }

    public static void sync(ServerPlayerEntity player, NeedsData data) {
        ServerPlayNetworking.send(player, new NeedsSyncPayload(
                data.getThirst(),
                data.getBladder(),
                data.getHygiene(),
                data.getTemperature()
        ));
    }
}
