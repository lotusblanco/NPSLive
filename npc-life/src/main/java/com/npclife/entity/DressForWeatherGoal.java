package com.npclife.entity;

import com.npclife.needs.ClothingWarmthRegistry;
import com.npclife.needs.TemperatureCalculator;
import com.npclife.social.RelationshipState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Этап 2: Подбор одежды NPC по погоде, помещению/улице и доминирующему настроению (задел под Этап 3).
 * При необходимости ищет более тёплую/лёгкую одежду в ближайших сундуках и шкафах.
 */
public class DressForWeatherGoal extends Goal {
    private static final EquipmentSlot[] CLOTHING_SLOTS = {
            EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.HEAD
    };

    private final NpcEntity npc;
    private final double speed;
    private int checkCooldownTicks = 40;
    private BlockPos targetContainerPos;

    public DressForWeatherGoal(NpcEntity npc, double speed) {
        this.npc = npc;
        this.speed = speed;
        this.setControls(EnumSet.of(Control.MOVE));
    }

    @Override
    public boolean canStart() {
        if (!"NONE".equals(this.npc.getActionState()) || this.npc.getTarget() != null) {
            return false;
        }
        if (this.checkCooldownTicks > 0) {
            this.checkCooldownTicks--;
            return false;
        }
        this.checkCooldownTicks = 100; // проверяем раз в 5 секунд

        // 1. Сначала пробуем переодеться из собственного инвентаря
        boolean changedLocally = equipBestFromInventory();

        // 2. Если всё ещё холодно (<-2.0), ищем тёплую одежду в ближайшем сундуке/шкафу
        float currentTotal = TemperatureCalculator.computeTargetTemperature(this.npc);
        if (currentTotal < -2.0F) {
            this.targetContainerPos = findWarmerContainer(currentTotal);
            return this.targetContainerPos != null;
        }
        return changedLocally && false;
    }

    @Override
    public boolean shouldContinue() {
        return this.targetContainerPos != null
                && "NONE".equals(this.npc.getActionState())
                && this.npc.getTarget() == null
                && this.npc.squaredDistanceTo(
                        this.targetContainerPos.getX() + 0.5,
                        this.targetContainerPos.getY() + 0.5,
                        this.targetContainerPos.getZ() + 0.5
                ) > 4.0D;
    }

    @Override
    public void start() {
        if (this.targetContainerPos != null) {
            this.npc.getNavigation().startMovingTo(
                    this.targetContainerPos.getX() + 0.5,
                    this.targetContainerPos.getY(),
                    this.targetContainerPos.getZ() + 0.5,
                    this.speed
            );
        }
    }

    @Override
    public void tick() {
        if (this.targetContainerPos == null) {
            return;
        }
        double distSq = this.npc.squaredDistanceTo(
                this.targetContainerPos.getX() + 0.5,
                this.targetContainerPos.getY() + 0.5,
                this.targetContainerPos.getZ() + 0.5
        );
        if (distSq <= 4.0D) {
            takeWarmerItemFromContainer(this.targetContainerPos);
            equipBestFromInventory();
            this.targetContainerPos = null;
            this.npc.getNavigation().stop();
        } else if (this.npc.getNavigation().isIdle()) {
            this.npc.getNavigation().startMovingTo(
                    this.targetContainerPos.getX() + 0.5,
                    this.targetContainerPos.getY(),
                    this.targetContainerPos.getZ() + 0.5,
                    this.speed
            );
        }
    }

    @Override
    public void stop() {
        this.targetContainerPos = null;
        this.npc.getNavigation().stop();
    }

    /**
     * Подбирает оптимальный комплект одежды из текущего экипированного + инвентаря NPC
     * с учётом целевой температуры и доминирующего настроения (NpcEntity.DominantMood).
     */
    private boolean equipBestFromInventory() {
        float envTemp = TemperatureCalculator.computeEnvironmentTemperature(this.npc);
        NpcEntity.DominantMood mood = this.npc.getDominantMood();
        float desiredTotalWarmth = Math.max(0.0F, -envTemp);
        boolean shyNearStranger = mood == NpcEntity.DominantMood.SHAME && hasNonCloseNearby(10.0D);
        if (shyNearStranger) {
            desiredTotalWarmth = Math.max(desiredTotalWarmth, 4.0F);
        } else if (mood == NpcEntity.DominantMood.LUST) {
            desiredTotalWarmth = Math.max(0.0F, desiredTotalWarmth - 3.0F);
        }
        SimpleInventory inv = this.npc.getNpcInventory();

        boolean changed = false;
        // Распределяем желаемое тепло по 4 слотам примерно пропорционально
        for (EquipmentSlot slot : CLOTHING_SLOTS) {
            float otherWorn = ClothingWarmthRegistry.computeWornWarmth(this.npc)
                    - ClothingWarmthRegistry.getWarmth(this.npc.getEquippedStack(slot));
            float slotDesired = Math.max(0.0F, desiredTotalWarmth - otherWorn);

            ItemStack current = this.npc.getEquippedStack(slot);
            float currentScore = scoreCandidate(current, slotDesired, envTemp, mood);

            int bestInvIndex = -1;
            float bestScore = currentScore;

            for (int i = 0; i < inv.size(); i++) {
                ItemStack candidate = inv.getStack(i);
                if (candidate.isEmpty()) {
                    continue;
                }
                if (ClothingWarmthRegistry.getSlotFor(candidate) != slot) {
                    continue;
                }
                float score = scoreCandidate(candidate, slotDesired, envTemp, mood);
                if (score > bestScore + 0.05F) {
                    bestScore = score;
                    bestInvIndex = i;
                }
            }

            if (bestInvIndex >= 0) {
                ItemStack chosen = inv.removeStack(bestInvIndex, 1);
                if (!current.isEmpty()) {
                    ItemStack remainder = inv.addStack(current.copy());
                    if (!remainder.isEmpty()) {
                        this.npc.dropStack(remainder);
                    }
                }
                this.npc.equipStack(slot, chosen);
                changed = true;
            } else if (!current.isEmpty() && ((envTemp >= 3.5F && ClothingWarmthRegistry.getWarmth(current) >= 2.0F)
                    || (mood == NpcEntity.DominantMood.LUST && (slot == EquipmentSlot.CHEST || slot == EquipmentSlot.HEAD)))) {
                // В сильную жару или при доминирующей Похоти снимаем часть одежды даже ниже нормы (0)
                if (inv.canInsert(current)) {
                    inv.addStack(current.copy());
                    this.npc.equipStack(slot, ItemStack.EMPTY);
                    changed = true;
                }
            }
        }
        return changed;
    }

    /**
     * Оценивает пригодность предмета одежды для слота.
     * В Этапе 3 сюда добавятся модификаторы от DominantMood.
     */
    private float scoreCandidate(ItemStack stack, float slotDesiredWarmth, float envTemp, NpcEntity.DominantMood mood) {
        if (stack == null || stack.isEmpty()) {
            return envTemp >= 3.5F ? 1.0F : -5.0F;
        }
        float warmth = ClothingWarmthRegistry.getWarmth(stack);
        float diff = Math.abs(warmth - slotDesiredWarmth);
        float weatherScore = 10.0F - diff * 2.0F;

        float moodBonus = switch (mood) {
            case LUST -> -ClothingWarmthRegistry.getWarmth(stack) * 0.8F;
            case SHAME -> ClothingWarmthRegistry.getWarmth(stack) * 0.7F;
            case NEUTRAL, HAPPINESS, SADNESS, CONFIDENCE, ANGER, ANXIETY, FATIGUE, INSPIRATION -> 0.0F;
        };

        return weatherScore + moodBonus;
    }

    private BlockPos findWarmerContainer(float currentTotalTemp) {
        World world = this.npc.getWorld();
        BlockPos origin = this.npc.getBlockPos();
        BlockPos bestPos = null;
        double bestDistSq = Double.MAX_VALUE;

        for (int dx = -16; dx <= 16; dx += 2) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -16; dz <= 16; dz += 2) {
                    BlockPos pos = origin.add(dx, dy, dz);
                    if (!this.npc.isInsideAllowedChunks(pos.getX() + 0.5, pos.getZ() + 0.5)) {
                        continue;
                    }
                    BlockEntity be = world.getBlockEntity(pos);
                    if (be instanceof Inventory container && hasWarmerClothing(container)) {
                        double d = pos.getSquaredDistance(origin);
                        if (d < bestDistSq) {
                            bestDistSq = d;
                            bestPos = pos.toImmutable();
                        }
                    }
                }
            }
        }
        return bestPos;
    }

    private boolean hasWarmerClothing(Inventory container) {
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getStack(i);
            EquipmentSlot slot = ClothingWarmthRegistry.getSlotFor(stack);
            if (slot != null) {
                float candidateWarmth = ClothingWarmthRegistry.getWarmth(stack);
                float wornWarmth = ClothingWarmthRegistry.getWarmth(this.npc.getEquippedStack(slot));
                if (candidateWarmth > wornWarmth + 0.4F) {
                    return true;
                }
            }
        }
        return false;
    }

    private void takeWarmerItemFromContainer(BlockPos pos) {
        BlockEntity be = this.npc.getWorld().getBlockEntity(pos);
        if (!(be instanceof Inventory container)) {
            return;
        }
        SimpleInventory npcInv = this.npc.getNpcInventory();
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getStack(i);
            EquipmentSlot slot = ClothingWarmthRegistry.getSlotFor(stack);
            if (slot == null) {
                continue;
            }
            float candidateWarmth = ClothingWarmthRegistry.getWarmth(stack);
            float wornWarmth = ClothingWarmthRegistry.getWarmth(this.npc.getEquippedStack(slot));
            if (candidateWarmth > wornWarmth + 0.4F) {
                ItemStack taken = container.removeStack(i, 1);
                if (!taken.isEmpty()) {
                    ItemStack remainder = npcInv.addStack(taken);
                    if (!remainder.isEmpty()) {
                        container.setStack(i, remainder);
                    }
                    container.markDirty();
                    return;
                }
            }
        }
    }

    private boolean hasNonCloseNearby(double radius) {
        if (!(this.npc.getWorld() instanceof ServerWorld sw)) {
            return false;
        }
        RelationshipState rel = RelationshipState.get(sw);
        String selfId = this.npc.getCharacterId().name();
        for (PlayerEntity player : sw.getPlayers()) {
            if (player.squaredDistanceTo(this.npc) <= radius * radius
                    && !rel.isCloseBetween(selfId, RelationshipState.PLAYER_ACTOR_ID)) {
                return true;
            }
        }
        for (NpcEntity other : sw.getEntitiesByClass(NpcEntity.class, this.npc.getBoundingBox().expand(radius), e -> e != this.npc)) {
            if (!rel.isCloseBetween(selfId, other.getCharacterId().name())) {
                return true;
            }
        }
        return false;
    }
}
