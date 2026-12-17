package com.npclife.entity;

import com.npclife.core.NpcCharacterId;
import com.npclife.core.Profession;
import com.npclife.needs.NeedsData;
import com.npclife.needs.TemperatureCalculator;
import com.npclife.social.RelationshipState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * Базовая сущность NPC для всех персонажей поселения.
 * Поддерживает 9 скинов, ограничение 3x3 чанков, 4 шкалы потребностей,
 * инвентарь (18 слотов), подбор предметов, просмотр по ПКМ и журнал событий.
 */
public class NpcEntity extends PathAwareEntity {
    private static final TrackedData<String> CHARACTER_ID =
            DataTracker.registerData(NpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> PROFESSION =
            DataTracker.registerData(NpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> ACTION_STATE =
            DataTracker.registerData(NpcEntity.class, TrackedDataHandlerRegistry.STRING);

    private static final int CHUNK_RADIUS = 1; // центральный чанк + по 1 чанку с каждой стороны (3x3 = 9 чанков)

    private NpcCharacterId characterId;
    private boolean hasHomeChunk;
    private int homeChunkX;
    private int homeChunkZ;
    private final NeedsData needs = new NeedsData();
    private final SimpleInventory inventory = new SimpleInventory(18);
    public enum DominantMood {
        NEUTRAL,
        HAPPINESS,
        SADNESS,
        LUST,
        CONFIDENCE,
        SHAME,
        ANGER,
        ANXIETY,
        FATIGUE,
        INSPIRATION
    }

    private final NpcMemoryLog memoryLog = new NpcMemoryLog();
    private DominantMood dominantMood = DominantMood.NEUTRAL;
    private int needsTickCounter;

    public NpcEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.characterId = NpcCharacterId.KWAME;
        this.setCanPickUpLoot(true);
    }

    public static DefaultAttributeContainer.Builder createNpcAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new ReturnToAllowedChunksGoal(this, 1.0D));
        this.goalSelector.add(2, new SeekNeedBlockGoal(this, 0.95D));
        this.goalSelector.add(3, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.add(4, new DressForWeatherGoal(this, 0.9D));
        this.goalSelector.add(5, new PickupNearbyItemsGoal(this, 0.9D));
        this.goalSelector.add(6, new BoundedWanderGoal(this, 0.8D));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(8, new LookAroundGoal(this));

    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(CHARACTER_ID, NpcCharacterId.KWAME.name());
        builder.add(PROFESSION, NpcCharacterId.KWAME.profession().name());
        builder.add(ACTION_STATE, "NONE");
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("CharacterId", this.characterId.name());
        nbt.putString("Profession", this.characterId.profession().name());
        nbt.putBoolean("HasHomeChunk", this.hasHomeChunk);
        if (this.hasHomeChunk) {
            nbt.putInt("HomeChunkX", this.homeChunkX);
            nbt.putInt("HomeChunkZ", this.homeChunkZ);
        }

        NbtCompound needsNbt = new NbtCompound();
        this.needs.writeNbt(needsNbt);
        nbt.put("Needs", needsNbt);

        nbt.put("Inventory", this.inventory.toNbtList(this.getRegistryManager()));

        NbtCompound memoryNbt = new NbtCompound();
        this.memoryLog.writeNbt(memoryNbt);
        nbt.put("MemoryLog", memoryNbt);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        NpcCharacterId parsed = NpcCharacterId.KWAME;
        if (nbt.contains("CharacterId", NbtElement.STRING_TYPE)) {
            String charId = nbt.getString("CharacterId");
            try {
                parsed = NpcCharacterId.valueOf(charId.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                parsed = NpcCharacterId.KWAME;
            }
        }
        setCharacterId(parsed);

        if (nbt.getBoolean("HasHomeChunk")) {
            this.hasHomeChunk = true;
            this.homeChunkX = nbt.getInt("HomeChunkX");
            this.homeChunkZ = nbt.getInt("HomeChunkZ");
        } else {
            this.hasHomeChunk = false;
        }

        if (nbt.contains("Needs", NbtElement.COMPOUND_TYPE)) {
            this.needs.readNbt(nbt.getCompound("Needs"));
        }

        if (nbt.contains("Inventory", NbtElement.LIST_TYPE)) {
            this.inventory.readNbtList(nbt.getList("Inventory", NbtElement.COMPOUND_TYPE), this.getRegistryManager());
        }

        if (nbt.contains("MemoryLog", NbtElement.COMPOUND_TYPE)) {
            this.memoryLog.readNbt(nbt.getCompound("MemoryLog"));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (!this.hasHomeChunk) {
                setHomeChunk(this.getBlockPos());
            } else if (!isInsideAllowedChunks(this.getX(), this.getZ())) {
                double centerX = this.homeChunkX * 16.0D + 8.0D;
                double centerZ = this.homeChunkZ * 16.0D + 8.0D;
                if (Math.abs(this.getX() - centerX) > 40.0D || Math.abs(this.getZ() - centerZ) > 40.0D) {
                    double minX = (this.homeChunkX - CHUNK_RADIUS) * 16.0D + 1.5D;
                    double maxX = (this.homeChunkX + CHUNK_RADIUS + 1) * 16.0D - 1.5D;
                    double minZ = (this.homeChunkZ - CHUNK_RADIUS) * 16.0D + 1.5D;
                    double maxZ = (this.homeChunkZ + CHUNK_RADIUS + 1) * 16.0D - 1.5D;
                    double safeX = MathHelper.clamp(this.getX(), minX, maxX);
                    double safeZ = MathHelper.clamp(this.getZ(), minZ, maxZ);
                    this.getNavigation().stop();
                    this.requestTeleport(safeX, this.getY(), safeZ);
                }
            }

            if (++this.needsTickCounter >= 20) {
                this.needsTickCounter = 0;
                float targetTemp = TemperatureCalculator.computeTargetTemperature(this);
                boolean movingFast = this.getVelocity().horizontalLengthSquared() > 0.01D;
                boolean inWater = this.isTouchingWater();
                boolean inRain = this.getWorld().hasRain(this.getBlockPos());
                this.needs.tickSecond(targetTemp, movingFast, inWater, inRain);
            float currentTemp = this.needs.getTemperature();
            if (currentTemp <= -9.5F && (this.getWorld().getTime() % 60L) < 20L) {
                this.damage(this.getDamageSources().freeze(), 1.0F);
            } else if (currentTemp >= 9.5F && (this.getWorld().getTime() % 60L) < 20L) {
                this.damage(this.getDamageSources().onFire(), 1.0F);
            }
            }
        }
    }

    @Override
    protected void loot(ItemEntity item) {
        ItemStack stack = item.getStack();
        if (stack.isEmpty() || !this.inventory.canInsert(stack)) {
            return;
        }
        int originalCount = stack.getCount();
        ItemStack remainder = this.inventory.addStack(stack.copy());
        int pickedUp = originalCount - remainder.getCount();
        if (pickedUp > 0) {
            this.triggerItemPickedUpByEntityCriteria(item);
            this.sendPickup(item, pickedUp);
            String itemName = Registries.ITEM.getId(stack.getItem()).toString();
            this.memoryLog.recordItemReceived("земли", itemName, pickedUp, this.getWorld().getTime());
            if (remainder.isEmpty()) {
                item.discard();
            } else {
                item.setStack(remainder);
            }
        }
    }

    @Override
    public boolean canPickupItem(ItemStack stack) {
        return !stack.isEmpty() && this.inventory.canInsert(stack);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        // Shift + ПКМ открывает социальное меню на клиенте (там же есть кнопка «Открыть инвентарь»).
        if (player.isSneaking()) {
            return ActionResult.SUCCESS;
        }
        if (!this.getWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
            openInventoryFor(serverPlayer);
        }
        return ActionResult.SUCCESS;
    }

    /**
     * Открывает инвентарь NPC (с краткой сводкой в чат). Если NPC считает игрока врагом — отказывает.
     * Используется и обычным ПКМ, и кнопкой «Открыть инвентарь» в социальном меню.
     */
    public void openInventoryFor(ServerPlayerEntity serverPlayer) {
        if (this.getWorld() instanceof ServerWorld sw) {
            RelationshipState rel = RelationshipState.get(sw);
            if (rel.isEnemyBetween(RelationshipState.PLAYER_ACTOR_ID, this.characterId.name())) {
                serverPlayer.sendMessage(Text.literal(
                        this.characterId.displayNameRu() + " считает вас врагом и не даёт открыть инвентарь."
                ), false);
                return;
            }
        }
        String summary = String.format(
                "%s (%s) | ХП: %.0f/%.0f | Сытость: %.0f/20 | Жажда: %.0f%% | Туалет: %.0f%% | Чистота: %.0f%% | Темп.: %+.1f",
                this.characterId.displayNameRu(),
                this.characterId.profession().displayNameRu(),
                this.getHealth(),
                this.getMaxHealth(),
                this.needs.getHunger(),
                this.needs.getThirst(),
                this.needs.getBladder(),
                this.needs.getHygiene(),
                this.needs.getTemperature()
        );
        serverPlayer.sendMessage(Text.literal(summary), false);

        serverPlayer.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new GenericContainerScreenHandler(
                        ScreenHandlerType.GENERIC_9X2, syncId, playerInventory, this.inventory, 2
                ),
                Text.literal(this.characterId.displayNameRu() + " — Инвентарь")
        ));
    }

    /**
     * Возвращает читаемый список предметов из инвентаря игрока (чтобы NPC/LLM могли видеть его содержимое).
     */
    public static List<String> inspectPlayerInventory(PlayerEntity player) {
        List<String> result = new ArrayList<>();
        if (player == null) {
            return result;
        }
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty()) {
                String id = Registries.ITEM.getId(stack.getItem()).toString();
                result.add(id + " x" + stack.getCount());
            }
        }
        return result;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (CHARACTER_ID.equals(data)) {
            String id = this.dataTracker.get(CHARACTER_ID);
            try {
                this.characterId = NpcCharacterId.valueOf(id);
            } catch (IllegalArgumentException e) {
                this.characterId = NpcCharacterId.KWAME;
            }
        }
    }

    public String getActionState() {
        return this.dataTracker.get(ACTION_STATE);
    }

    public void setActionState(String state) {
        this.dataTracker.set(ACTION_STATE, state != null ? state : "NONE");
    }

    public NeedsData getNeeds() {
        return needs;
    }

    public SimpleInventory getNpcInventory() {
        return inventory;
    }

    public DominantMood getDominantMood() {
        return this.dominantMood;
    }

    public void setDominantMood(DominantMood mood) {
        this.dominantMood = mood == null ? DominantMood.NEUTRAL : mood;
    }

    public NpcMemoryLog getMemoryLog() {
        return memoryLog;
    }

    public void setHomeChunk(BlockPos pos) {
        if (pos != null) {
            this.homeChunkX = pos.getX() >> 4;
            this.homeChunkZ = pos.getZ() >> 4;
            this.hasHomeChunk = true;
        }
    }

    public boolean hasHomeChunk() {
        return this.hasHomeChunk;
    }

    public int getHomeChunkX() {
        return this.homeChunkX;
    }

    public int getHomeChunkZ() {
        return this.homeChunkZ;
    }

    public boolean isInsideAllowedChunks(double x, double z) {
        if (!this.hasHomeChunk) {
            return true;
        }
        int chunkX = MathHelper.floor(x) >> 4;
        int chunkZ = MathHelper.floor(z) >> 4;
        return Math.abs(chunkX - this.homeChunkX) <= CHUNK_RADIUS
                && Math.abs(chunkZ - this.homeChunkZ) <= CHUNK_RADIUS;
    }

    public boolean isWithinAllowedChunks(BlockPos pos) {
        return pos != null && isInsideAllowedChunks(pos.getX() + 0.5D, pos.getZ() + 0.5D);
    }

    public NpcCharacterId getCharacterId() {
        return characterId;
    }

    public void setCharacterId(NpcCharacterId characterId) {
        this.characterId = characterId != null ? characterId : NpcCharacterId.KWAME;
        this.dataTracker.set(CHARACTER_ID, this.characterId.name());
        this.dataTracker.set(PROFESSION, this.characterId.profession().name());
        this.setCustomName(Text.literal(this.characterId.displayNameRu()));
        this.setCustomNameVisible(true);
    }

    public Profession getProfession() {
        return characterId.profession();
    }

    @Override
    public Text getDisplayName() {
        return Text.literal(characterId.displayNameRu());
    }

    public static NpcEntity spawn(ServerWorld world, NpcCharacterId characterId, BlockPos pos) {
        NpcEntity npc = new NpcEntity(ModNpcEntities.NPC_ENTITY, world);
        npc.setCharacterId(characterId);
        npc.setHomeChunk(pos);
        npc.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        world.spawnEntityAndPassengers(npc);
        return npc;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean damaged = super.damage(source, amount);
        if (damaged && !this.getWorld().isClient && this.getWorld() instanceof ServerWorld sw) {
            // Шкала «Враг» (+1) теперь начисляется в HitReactionService при реакции «Обидеться»,
            // чтобы удар не считался дважды. Здесь остаётся только запись в память.
            if (source.getAttacker() instanceof PlayerEntity attacker) {
                this.memoryLog.recordPlayerHit(attacker.getName().getString(), amount, this.getWorld().getTime());
            }
        }
        return damaged;
    }

    private static final class PickupNearbyItemsGoal extends Goal {
        private final NpcEntity npc;
        private final double speed;
        private ItemEntity targetItem;
        private int cooldown;

        PickupNearbyItemsGoal(NpcEntity npc, double speed) {
            this.npc = npc;
            this.speed = speed;
            this.setControls(EnumSet.of(Control.MOVE));
        }

        @Override
        public boolean canStart() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            List<ItemEntity> items = this.npc.getWorld().getEntitiesByClass(
                    ItemEntity.class,
                    this.npc.getBoundingBox().expand(8.0D, 3.0D, 8.0D),
                    item -> item.isAlive()
                            && !item.cannotPickup()
                            && this.npc.isInsideAllowedChunks(item.getX(), item.getZ())
                            && this.npc.canPickupItem(item.getStack())
            );
            if (items.isEmpty()) {
                this.cooldown = 30;
                return false;
            }
            this.targetItem = items.get(0);
            return true;
        }

        @Override
        public boolean shouldContinue() {
            return this.targetItem != null
                    && this.targetItem.isAlive()
                    && this.npc.isInsideAllowedChunks(this.targetItem.getX(), this.targetItem.getZ())
                    && this.npc.canPickupItem(this.targetItem.getStack());
        }

        @Override
        public void start() {
            if (this.targetItem != null) {
                this.npc.getNavigation().startMovingTo(this.targetItem, this.speed);
            }
        }

        @Override
        public void stop() {
            this.targetItem = null;
            this.cooldown = 20;
        }

        @Override
        public void tick() {
            if (this.targetItem != null && this.npc.getNavigation().isIdle()) {
                this.npc.getNavigation().startMovingTo(this.targetItem, this.speed);
            }
        }
    }

    private static final class BoundedWanderGoal extends WanderAroundFarGoal {
        private final NpcEntity npc;

        BoundedWanderGoal(NpcEntity npc, double speed) {
            super(npc, speed);
            this.npc = npc;
        }

        @Override
        public boolean canStart() {
            if (this.npc.hasHomeChunk() && !this.npc.isInsideAllowedChunks(this.npc.getX(), this.npc.getZ())) {
                return false;
            }
            return super.canStart();
        }

        @Override
        protected Vec3d getWanderTarget() {
            for (int i = 0; i < 4; i++) {
                Vec3d candidate = super.getWanderTarget();
                if (candidate == null) {
                    return null;
                }
                if (this.npc.isInsideAllowedChunks(candidate.x, candidate.z)) {
                    return candidate;
                }
            }
            return null;
        }
    }

    private static final class ReturnToAllowedChunksGoal extends Goal {
        private final NpcEntity npc;
        private final double speed;
        private int repathTicks;

        ReturnToAllowedChunksGoal(NpcEntity npc, double speed) {
            this.npc = npc;
            this.speed = speed;
            this.setControls(EnumSet.of(Control.MOVE));
        }

        @Override
        public boolean canStart() {
            return this.npc.hasHomeChunk() && !this.npc.isInsideAllowedChunks(this.npc.getX(), this.npc.getZ());
        }

        @Override
        public boolean shouldContinue() {
            return this.npc.hasHomeChunk() && !this.npc.isInsideAllowedChunks(this.npc.getX(), this.npc.getZ());
        }

        @Override
        public void start() {
            this.repathTicks = 0;
            moveTowardHome();
        }

        @Override
        public void tick() {
            if (--this.repathTicks <= 0 || this.npc.getNavigation().isIdle()) {
                this.repathTicks = 20;
                moveTowardHome();
            }
        }

        private void moveTowardHome() {
            double targetX = this.npc.getHomeChunkX() * 16.0D + 8.0D;
            double targetZ = this.npc.getHomeChunkZ() * 16.0D + 8.0D;
            this.npc.getNavigation().startMovingTo(targetX, this.npc.getY(), targetZ, this.speed);
        }
    }
}