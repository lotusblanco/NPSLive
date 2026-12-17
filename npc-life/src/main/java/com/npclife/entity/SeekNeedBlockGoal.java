package com.npclife.entity;

import com.npclife.needs.NeedsData;
import com.npclife.registry.NpcLifeBlocks;
import com.npclife.registry.NpcLifeItems;
import com.npclife.social.RelationshipState;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.List;

/**
 * AI-цель для NPC:
 * - туалет (>= 75%): 5 секунд (100 тиков) с анимацией сидения;
 * - жажда (<= 10%): пьёт из инвентаря или идёт к источнику воды / сундуку с напитками;
 * - голод (сытость <= 12 из 20, то есть 4+ пустых ячейки): ест из инвентаря,
 *   ищет еду в сундуках или просит у другого NPC / игрока;
 * - чистота (<= 30%): 10 секунд (200 тиков) в душе/умывальнике с анимацией и частицами воды.
 */
public class SeekNeedBlockGoal extends Goal {
    private static final int TOILET_TICKS = 100; // 5 секунд
    private static final int SHOWER_TICKS = 200; // 10 секунд
    private static final int DRINK_TICKS = 30;   // 1.5 секунды
    private static final float THIRST_TRIGGER = 10.0F;
    private static final float HUNGER_TRIGGER = 12.0F; // <= 12 из 20 (4 и более пустых ячейки)

    private enum NeedType {
        NONE,
        BLADDER,
        THIRST_WATER_OR_CHEST,
        HUNGER_CHEST,
        HUNGER_ASK_NPC,
        HUNGER_ASK_PLAYER,
        HYGIENE
    }

    private final NpcEntity npc;
    private final double speed;
    private NeedType activeNeed = NeedType.NONE;
    private BlockPos targetPos;
    private Entity targetEntity;
    private int cooldownTicks;
    private int useTicks;
    private int travelFailTicks;
    private int askPlayerCooldownTicks;

    public SeekNeedBlockGoal(NpcEntity npc, double speed) {
        this.npc = npc;
        this.speed = speed;
        this.setControls(EnumSet.of(Control.MOVE));
    }

    @Override
    public boolean canStart() {
        if (this.npc.getWorld().isClient) {
            return false;
        }
        if (this.askPlayerCooldownTicks > 0) {
            this.askPlayerCooldownTicks--;
        }
        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
            return false;
        }

        NeedsData needs = this.npc.getNeeds();

        // 1. Сначала пробуем утолить жажду (<= 10%) или голод (<= 12) из своего инвентаря мгновенно
        if (needs.getThirst() <= THIRST_TRIGGER && tryDrinkFromOwnInventory()) {
            this.cooldownTicks = 40;
            return false;
        }
        if (needs.getHunger() <= HUNGER_TRIGGER && tryEatFromOwnInventory()) {
            this.cooldownTicks = 40;
            return false;
        }

        // 2. Иначе выбираем самую срочную потребность для похода к блоку/сущности
        if (needs.getBladder() >= 75.0F) {
            BlockPos toilet = findNearestToilet();
            if (toilet != null) {
                return startBlockTarget(NeedType.BLADDER, toilet);
            }
        }

        if (needs.getThirst() <= THIRST_TRIGGER) {
            BlockPos waterOrDrinkChest = findNearestWaterOrDrinkChest();
            if (waterOrDrinkChest != null) {
                return startBlockTarget(NeedType.THIRST_WATER_OR_CHEST, waterOrDrinkChest);
            }
        }

        if (needs.getHunger() <= HUNGER_TRIGGER) {
            BlockPos foodChest = findNearestFoodChest();
            if (foodChest != null) {
                return startBlockTarget(NeedType.HUNGER_CHEST, foodChest);
            }
            NpcEntity donorNpc = findNearbyNpcWithFood();
            if (donorNpc != null) {
                this.activeNeed = NeedType.HUNGER_ASK_NPC;
                this.targetEntity = donorNpc;
                this.targetPos = null;
                this.useTicks = 0;
                this.travelFailTicks = 0;
                return true;
            }
            if (this.askPlayerCooldownTicks <= 0) {
                PlayerEntity player = this.npc.getWorld().getClosestPlayer(this.npc, 16.0D);
                if (player != null) {
                    this.activeNeed = NeedType.HUNGER_ASK_PLAYER;
                    this.targetEntity = player;
                    this.targetPos = null;
                    this.useTicks = 0;
                    this.travelFailTicks = 0;
                    return true;
                }
            }
        }

        if (needs.getHygiene() <= 30.0F) {
            BlockPos shower = findNearestHygieneBlock();
            if (shower != null) {
                return startBlockTarget(NeedType.HYGIENE, shower);
            }
        }

        this.cooldownTicks = 60;
        return false;
    }

    private boolean startBlockTarget(NeedType type, BlockPos pos) {
        this.activeNeed = type;
        this.targetPos = pos;
        this.targetEntity = null;
        this.useTicks = 0;
        this.travelFailTicks = 0;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        if (this.activeNeed == NeedType.NONE || this.travelFailTicks >= 160) {
            return false;
        }
        if (this.targetPos != null) {
            return this.npc.isInsideAllowedChunks(this.targetPos.getX() + 0.5, this.targetPos.getZ() + 0.5);
        }
        if (this.targetEntity != null) {
            return this.targetEntity.isAlive()
                    && this.npc.isInsideAllowedChunks(this.targetEntity.getX(), this.targetEntity.getZ());
        }
        return false;
    }

    @Override
    public void start() {
        if (this.targetPos != null) {
            this.npc.getNavigation().startMovingTo(
                    this.targetPos.getX() + 0.5,
                    this.targetPos.getY(),
                    this.targetPos.getZ() + 0.5,
                    this.speed
            );
        } else if (this.targetEntity != null) {
            this.npc.getNavigation().startMovingTo(this.targetEntity, this.speed);
        }
    }

    @Override
    public void stop() {
        this.npc.setActionState("NONE");
        this.activeNeed = NeedType.NONE;
        this.targetPos = null;
        this.targetEntity = null;
        this.useTicks = 0;
        this.travelFailTicks = 0;
        this.cooldownTicks = 40;
    }

    @Override
    public void tick() {
        if (this.targetEntity != null) {
            tickEntityTarget();
            return;
        }
        if (this.targetPos == null) {
            return;
        }

        double distSq = this.npc.squaredDistanceTo(
                this.targetPos.getX() + 0.5,
                this.targetPos.getY() + 0.5,
                this.targetPos.getZ() + 0.5
        );

        if (distSq <= 5.5D || this.useTicks > 0) {
            this.npc.getNavigation().stop();
            this.useTicks++;

            if (this.activeNeed == NeedType.BLADDER) {
                this.npc.setActionState("TOILET");
                this.npc.setPosition(
                        this.targetPos.getX() + 0.5,
                        this.targetPos.getY() + 0.25,
                        this.targetPos.getZ() + 0.5
                );
            } else if (this.activeNeed == NeedType.HYGIENE) {
                this.npc.setActionState("SHOWER");
                if (this.useTicks % 4 == 0 && this.npc.getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(
                            ParticleTypes.FALLING_WATER,
                            this.npc.getX(),
                            this.npc.getY() + 2.1,
                            this.npc.getZ(),
                            4, 0.2, 0.1, 0.2, 0.01
                    );
                }
            }

            if (this.useTicks >= requiredTicksFor(this.activeNeed)) {
                satisfyBlockNeed();
                this.activeNeed = NeedType.NONE;
            }
        } else {
            this.travelFailTicks++;
            if (this.npc.getNavigation().isIdle()) {
                this.npc.getNavigation().startMovingTo(
                        this.targetPos.getX() + 0.5,
                        this.targetPos.getY(),
                        this.targetPos.getZ() + 0.5,
                        this.speed
                );
            }
        }
    }

    private void tickEntityTarget() {
        double distSq = this.npc.squaredDistanceTo(this.targetEntity);
        if (distSq <= 6.25D) {
            this.npc.getNavigation().stop();
            if (this.activeNeed == NeedType.HUNGER_ASK_NPC && this.targetEntity instanceof NpcEntity donor) {
                requestFoodFromNpc(donor);
            } else if (this.activeNeed == NeedType.HUNGER_ASK_PLAYER && this.targetEntity instanceof PlayerEntity player) {
                player.sendMessage(Text.literal(
                        this.npc.getCharacterId().displayNameRu()
                                + ": Есть что поесть? У меня и в сундуках поселения закончилась еда."
                ), false);
                this.askPlayerCooldownTicks = 500; // не спамим чаще раза в 25 секунд
            }
            this.activeNeed = NeedType.NONE;
        } else {
            this.travelFailTicks++;
            if (this.npc.getNavigation().isIdle()) {
                this.npc.getNavigation().startMovingTo(this.targetEntity, this.speed);
            }
        }
    }

    private int requiredTicksFor(NeedType need) {
        return switch (need) {
            case BLADDER -> TOILET_TICKS;
            case HYGIENE -> SHOWER_TICKS;
            case THIRST_WATER_OR_CHEST, HUNGER_CHEST -> DRINK_TICKS;
            default -> 0;
        };
    }

    private void satisfyBlockNeed() {
        NeedsData needs = this.npc.getNeeds();
        switch (this.activeNeed) {
            case BLADDER -> needs.setBladder(0.0F);
            case HYGIENE -> needs.setHygiene(100.0F);
            case THIRST_WATER_OR_CHEST -> {
                BlockEntity be = this.npc.getWorld().getBlockEntity(this.targetPos);
                if (be instanceof Inventory container) {
                    if (consumeDrinkFromContainer(container)) {
                        needs.setThirst(100.0F);
                        needs.addBladder(15.0F);
                    }
                } else {
                    needs.setThirst(100.0F);
                    needs.addBladder(15.0F);
                }
            }
            case HUNGER_CHEST -> {
                BlockEntity be = this.npc.getWorld().getBlockEntity(this.targetPos);
                if (be instanceof Inventory container) {
                    takeFoodFromContainerAndEat(container);
                }
            }
            default -> {
            }
        }
    }

    private boolean tryDrinkFromOwnInventory() {
        SimpleInventory inv = this.npc.getNpcInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (isDrinkableStack(stack)) {
                stack.decrement(1);
                inv.markDirty();
                this.npc.getNeeds().addThirst(40.0F);
                this.npc.getNeeds().addBladder(12.0F);
                return true;
            }
        }
        return false;
    }

    private boolean tryEatFromOwnInventory() {
        SimpleInventory inv = this.npc.getNpcInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (isEdibleStack(stack)) {
                eatOneStack(stack, inv);
                return true;
            }
        }
        return false;
    }

    private void eatOneStack(ItemStack stack, Inventory inv) {
        FoodComponent food = stack.get(DataComponentTypes.FOOD);
        int nutrition = food != null ? Math.max(2, food.nutrition()) : 4;
        this.npc.getNeeds().addHunger(nutrition);
        stack.decrement(1);
        inv.markDirty();
    }

    private boolean consumeDrinkFromContainer(Inventory container) {
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getStack(i);
            if (isDrinkableStack(stack)) {
                stack.decrement(1);
                container.markDirty();
                return true;
            }
        }
        return false;
    }

    private void takeFoodFromContainerAndEat(Inventory container) {
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getStack(i);
            if (isEdibleStack(stack)) {
                // Берём 1 на еду сразу и, если есть запас, ещё 1 в инвентарь
                eatOneStack(stack, container);
                if (!stack.isEmpty() && this.npc.getNpcInventory().canInsert(stack)) {
                    ItemStack oneExtra = stack.split(1);
                    this.npc.getNpcInventory().addStack(oneExtra);
                    container.markDirty();
                }
                return;
            }
        }
    }

    private void requestFoodFromNpc(NpcEntity donor) {
        SimpleInventory donorInv = donor.getNpcInventory();
        for (int i = 0; i < donorInv.size(); i++) {
            ItemStack stack = donorInv.getStack(i);
            if (isEdibleStack(stack)) {
                ItemStack gift = stack.split(1);
                donorInv.markDirty();
                String itemName = Registries.ITEM.getId(gift.getItem()).toString();
                this.npc.getMemoryLog().recordItemReceived(
                        donor.getCharacterId().displayNameRu(), itemName, 1, this.npc.getWorld().getTime());
                FoodComponent food = gift.get(DataComponentTypes.FOOD);
                this.npc.getNeeds().addHunger(food != null ? Math.max(2, food.nutrition()) : 4);
                broadcastNearby(this.npc.getCharacterId().displayNameRu()
                        + " попросил еду у " + donor.getCharacterId().displayNameRu() + ".");
                return;
            }
        }
    }

    private void broadcastNearby(String text) {
        if (this.npc.getWorld() instanceof ServerWorld serverWorld) {
            for (PlayerEntity player : serverWorld.getPlayers()) {
                if (player.squaredDistanceTo(this.npc) <= 256.0D) {
                    player.sendMessage(Text.literal(text), false);
                }
            }
        }
    }

    private static boolean isDrinkableStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item == Items.POTION
                || item == Items.MILK_BUCKET
                || item == Items.HONEY_BOTTLE;
    }

    private static boolean isEdibleStack(ItemStack stack) {
        return !stack.isEmpty() && stack.contains(DataComponentTypes.FOOD);
    }

    private NpcEntity findNearbyNpcWithFood() {
        List<NpcEntity> npcs = this.npc.getWorld().getEntitiesByClass(
                NpcEntity.class,
                this.npc.getBoundingBox().expand(24.0D, 6.0D, 24.0D),
                other -> other != this.npc
                        && other.isAlive()
                        && this.npc.isInsideAllowedChunks(other.getX(), other.getZ())
                        && countEdibleItems(other.getNpcInventory()) >= 2
        );
        return npcs.isEmpty() ? null : npcs.get(0);
    }

    private static int countEdibleItems(Inventory inv) {
        int total = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (isEdibleStack(stack)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private BlockPos findNearestToilet() {
        return findNearestMatching(pos -> this.npc.getWorld().getBlockState(pos).getBlock() == NpcLifeItems.NEW_052_TOILET);
    }

    private BlockPos findNearestHygieneBlock() {
        return findNearestMatching(pos -> {
            Block b = this.npc.getWorld().getBlockState(pos).getBlock();
            return b == NpcLifeItems.NEW_053_SHOWER
                    || b == NpcLifeBlocks.DOM_011_WASHBASIN
                    || b == NpcLifeBlocks.DOM_016_WASH_TUB
                    || this.npc.getWorld().getFluidState(pos).isOf(Fluids.WATER);
        });
    }

    private BlockPos findNearestWaterOrDrinkChest() {
        return findNearestMatching(pos -> {
            World world = this.npc.getWorld();
            Block b = world.getBlockState(pos).getBlock();
            if (b == NpcLifeBlocks.DOM_009_WATER_BARREL
                    || b == NpcLifeBlocks.DOM_014_RIVER_WATER_DOCK
                    || b == NpcLifeBlocks.DOM_032_BEVERAGE_KEG
                    || world.getFluidState(pos).isOf(Fluids.WATER)) {
                return true;
            }
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof Inventory container) {
                for (int i = 0; i < container.size(); i++) {
                    if (isDrinkableStack(container.getStack(i))) {
                        return true;
                    }
                }
            }
            return false;
        });
    }

    private BlockPos findNearestFoodChest() {
        return findNearestMatching(pos -> {
            BlockEntity be = this.npc.getWorld().getBlockEntity(pos);
            if (be instanceof Inventory container) {
                for (int i = 0; i < container.size(); i++) {
                    if (isEdibleStack(container.getStack(i))) {
                        return true;
                    }
                }
            }
            return false;
        });
    }

    private BlockPos findNearestMatching(java.util.function.Predicate<BlockPos> predicate) {
        BlockPos origin = this.npc.getBlockPos();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;

        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (!this.npc.isInsideAllowedChunks(x + 0.5, z + 0.5)) {
                    continue;
                }
                for (int dy = -4; dy <= 4; dy++) {
                    mutable.set(x, origin.getY() + dy, z);
                    if (predicate.test(mutable)) {
                        double d = origin.getSquaredDistance(mutable);
                        if (d < bestDistSq) {
                            bestDistSq = d;
                            best = mutable.toImmutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    private boolean isEnemyWith(net.minecraft.entity.Entity other) {
        if (!(this.npc.getWorld() instanceof net.minecraft.server.world.ServerWorld sw)) {
            return false;
        }
        String otherId = RelationshipState.actorIdOf(other);
        if (otherId == null) {
            return false;
        }
        return RelationshipState.get(sw).isEnemyBetween(this.npc.getCharacterId().name(), otherId);
    }
}
