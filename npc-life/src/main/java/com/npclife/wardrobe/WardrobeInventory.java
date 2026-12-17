package com.npclife.wardrobe;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;

public class WardrobeInventory extends SimpleInventory {
    public static final int OUTFIT_SLOTS = OutfitSlot.values().length;
    public static final int ACCESSORY_SLOTS = AccessoryGroup.values().length;
    public static final int TOTAL_SLOTS = OUTFIT_SLOTS + ACCESSORY_SLOTS;

    private final PlayerEntity ownerPlayer;
    private boolean npclife$syncing = false;

    public WardrobeInventory() {
        this(null);
    }

    public WardrobeInventory(PlayerEntity ownerPlayer) {
        super(TOTAL_SLOTS);
        this.ownerPlayer = ownerPlayer;
    }

    public ItemStack getOutfitStack(OutfitSlot slot) {
        return getStack(slot.ordinal());
    }

    public void setOutfitStack(OutfitSlot slot, ItemStack stack) {
        setStack(slot.ordinal(), stack);
        npclife$syncToVanillaArmor(slot, stack);
    }

    private void npclife$syncToVanillaArmor(OutfitSlot slot, ItemStack stack) {
        if (npclife$syncing || ownerPlayer == null || ownerPlayer.getWorld().isClient) return;
        npclife$syncing = true;
        try {
            EquipmentSlot equipSlot = switch (slot) {
                case HEAD -> EquipmentSlot.HEAD;
                case TORSO -> EquipmentSlot.CHEST;
                case LEGS -> EquipmentSlot.LEGS;
                case FOOTWEAR -> EquipmentSlot.FEET;
                default -> null;
            };
            if (equipSlot != null) {
                ItemStack currentArmor = ownerPlayer.getEquippedStack(equipSlot);
                if (!ItemStack.areEqual(currentArmor, stack)) {
                    ownerPlayer.equipStack(equipSlot, stack);
                }
            }
        } finally {
            npclife$syncing = false;
        }
    }

    public ItemStack getAccessoryStack(AccessoryGroup group) {
        return getStack(OUTFIT_SLOTS + group.ordinal());
    }

    public void setAccessoryStack(AccessoryGroup group, ItemStack stack) {
        setStack(OUTFIT_SLOTS + group.ordinal(), stack);
    }

    public boolean canEquipInSlot(int slotIndex, ItemStack stack) {
        if (stack.isEmpty()) return true;
        if (slotIndex >= 0 && slotIndex < OUTFIT_SLOTS) {
            return WardrobeSlotMatcher.matchesOutfitSlot(stack, OutfitSlot.values()[slotIndex]);
        }
        if (slotIndex >= OUTFIT_SLOTS && slotIndex < TOTAL_SLOTS) {
            return WardrobeSlotMatcher.matchesAccessoryGroup(stack, AccessoryGroup.values()[slotIndex - OUTFIT_SLOTS]);
        }
        return false;
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return canEquipInSlot(slot, stack);
    }

    @Override
    public int getMaxCountPerStack() {
        return 1;
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        if (ownerPlayer != null) {
            return ownerPlayer == player && player.isAlive();
        }
        return true;
    }

    public NbtList toNbt(RegistryWrapper.WrapperLookup registries) {
        NbtList list = new NbtList();
        for (int i = 0; i < this.size(); i++) {
            ItemStack stack = this.getStack(i);
            if (!stack.isEmpty()) {
                NbtCompound itemTag = new NbtCompound();
                itemTag.putByte("Slot", (byte) i);
                list.add(stack.encode(registries, itemTag));
            }
        }
        return list;
    }

    public void readNbt(NbtList list, RegistryWrapper.WrapperLookup registries) {
        this.clear();
        for (int i = 0; i < list.size(); i++) {
            NbtCompound itemTag = list.getCompound(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot >= 0 && slot < this.size()) {
                ItemStack.fromNbt(registries, itemTag).ifPresent(stack -> this.setStack(slot, stack));
            }
        }
    }
}
