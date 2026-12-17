package com.npclife.screen;

import com.npclife.wardrobe.AccessoryGroup;
import com.npclife.wardrobe.OutfitSlot;
import com.npclife.wardrobe.WardrobeHolder;
import com.npclife.wardrobe.WardrobeInventory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class WardrobeScreenHandler extends ScreenHandler {
    private final WardrobeInventory wardrobe;
    private final int targetEntityId;

    public WardrobeScreenHandler(int syncId, PlayerInventory playerInventory, WardrobeOpenData data) {
        this(syncId, playerInventory, resolveClientWardrobe(playerInventory.player, data.entityId()), data.entityId());
    }

    public WardrobeScreenHandler(int syncId, PlayerInventory playerInventory, WardrobeInventory wardrobe, int targetEntityId) {
        super(ModScreenHandlers.WARDROBE, syncId);
        this.wardrobe = wardrobe;
        this.targetEntityId = targetEntityId;
        checkSize(wardrobe, WardrobeInventory.TOTAL_SLOTS);
        wardrobe.onOpen(playerInventory.player);

        for (int i = 0; i < 4; i++) {
            this.addSlot(new WardrobeSlot(wardrobe, i, 8, 18 + i * 18));
        }
        for (int i = 0; i < 4; i++) {
            this.addSlot(new WardrobeSlot(wardrobe, 4 + i, 28, 18 + i * 18));
        }
        for (int i = 0; i < 5; i++) {
            this.addSlot(new WardrobeSlot(wardrobe, 8 + i, 152, 8 + i * 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 108 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 166));
        }
    }

    private static WardrobeInventory resolveClientWardrobe(PlayerEntity player, int entityId) {
        if (entityId < 0 && player instanceof WardrobeHolder holder) {
            return holder.npclife$getWardrobe();
        }
        if (entityId >= 0 && player.getWorld() != null) {
            Entity entity = player.getWorld().getEntityById(entityId);
            if (entity instanceof WardrobeHolder holder) {
                return holder.npclife$getWardrobe();
            }
        }
        return new WardrobeInventory();
    }

    public int getTargetEntityId() {
        return targetEntityId;
    }

    public WardrobeInventory getWardrobe() {
        return wardrobe;
    }

    public static Text getSlotTooltipName(int slotIndex) {
        if (slotIndex >= 0 && slotIndex < OutfitSlot.values().length) {
            return switch (OutfitSlot.values()[slotIndex]) {
                case HEAD -> Text.literal("Голова (шапка/шляпа)");
                case TORSO -> Text.literal("Торс (рубашка/куртка/платье)");
                case LEGS -> Text.literal("Ноги (брюки/юбка)");
                case FOOTWEAR -> Text.literal("Обувь");
                case HEADWEAR -> Text.literal("Головной убор / ободок");
                case BRA -> Text.literal("Нижний верх");
                case UNDERWEAR -> Text.literal("Нижнее бельё");
                case SOCKS -> Text.literal("Носки / чулки");
            };
        }
        int accIdx = slotIndex - OutfitSlot.values().length;
        if (accIdx >= 0 && accIdx < AccessoryGroup.values().length) {
            return switch (AccessoryGroup.values()[accIdx]) {
                case FACE_EYES -> Text.literal("Лицо / очки");
                case NECK_CHEST -> Text.literal("Шея / грудь");
                case HAIR_EARS -> Text.literal("Волосы / уши");
                case WRIST_HANDS -> Text.literal("Запястья / перчатки");
                case WAIST_BAG -> Text.literal("Пояс / сумка");
            };
        }
        return Text.empty();
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasStack()) {
            ItemStack originalStack = slot.getStack();
            newStack = originalStack.copy();
            if (slotIndex < WardrobeInventory.TOTAL_SLOTS) {
                if (!this.insertItem(originalStack, WardrobeInventory.TOTAL_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.insertItem(originalStack, 0, WardrobeInventory.TOTAL_SLOTS, false)) {
                return ItemStack.EMPTY;
            }

            if (originalStack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        return newStack;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        if (targetEntityId >= 0) {
            Entity target = player.getWorld().getEntityById(targetEntityId);
            return target != null && target.isAlive() && target.distanceTo(player) <= 8.0f;
        }
        return this.wardrobe.canPlayerUse(player);
    }

    private static class WardrobeSlot extends Slot {
        private final WardrobeInventory wardrobe;

        public WardrobeSlot(WardrobeInventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
            this.wardrobe = inventory;
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return wardrobe.canEquipInSlot(this.getIndex(), stack);
        }

        @Override
        public int getMaxItemCount() {
            return 1;
        }
    }
}
