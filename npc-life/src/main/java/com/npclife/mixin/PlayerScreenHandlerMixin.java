package com.npclife.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Отключает классическую 2x2 панель крафта в инвентаре игрока.
 * Слоты крафта (0-4) оставляются в списке (для сохранения индексов брони),
 * но запрещают вставку и извлечение предметов.
 */
@Mixin(PlayerScreenHandler.class)
public abstract class PlayerScreenHandlerMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void npclife$disableCraftingSlots(CallbackInfo ci) {
        PlayerScreenHandler handler = (PlayerScreenHandler) (Object) this;
        // Слоты 0-3: вход крафта, слот 4: результат крафта
        // Делаем их нерабочими, чтобы игрок не мог крафить классическим способом
        for (int i = 0; i < 5; i++) {
            Slot original = handler.slots.get(i);
            handler.slots.set(i, new Slot(original.npclife$getInventory(), original.getId(), original.x, original.y) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean canTakeItems(PlayerEntity player) {
                    return false;
                }
            });
        }
    }
}
