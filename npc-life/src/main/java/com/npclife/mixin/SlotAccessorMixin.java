package com.npclife.mixin;

import net.minecraft.inventory.Inventory;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Экспонирует защищённое поле {@link Slot#inventory} для использования в
 * {@link PlayerScreenHandlerMixin} при замене слотов крафта.
 */
@Mixin(Slot.class)
public abstract class SlotAccessorMixin {
    @Unique
    public Inventory npclife$getInventory() {
        return inventory;
    }
}