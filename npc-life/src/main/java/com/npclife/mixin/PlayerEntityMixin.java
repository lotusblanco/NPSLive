package com.npclife.mixin;

import com.npclife.wardrobe.ModClothingItem;
import com.npclife.wardrobe.OutfitSlot;
import com.npclife.wardrobe.WardrobeHolder;
import com.npclife.wardrobe.WardrobeInventory;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity implements WardrobeHolder {
    @Unique
    private final WardrobeInventory npclife$wardrobe = new WardrobeInventory((PlayerEntity) (Object) this);

    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public WardrobeInventory npclife$getWardrobe() {
        return this.npclife$wardrobe;
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void npclife$writeWardrobeNbt(NbtCompound nbt, CallbackInfo ci) {
        nbt.put("NpcLifeWardrobe", this.npclife$wardrobe.toNbt(this.getRegistryManager()));
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void npclife$readWardrobeNbt(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains("NpcLifeWardrobe", NbtElement.LIST_TYPE)) {
            this.npclife$wardrobe.readNbt(nbt.getList("NpcLifeWardrobe", NbtElement.COMPOUND_TYPE), this.getRegistryManager());
        }
    }

    /**
     * Синхронизирует надетую броню/одежду из классических ячеек в гардероб NPC Life,
     * чтобы одежда была видна и в гардеробном интерфейсе.
     */
    @Inject(method = "equipStack", at = @At("TAIL"))
    private void npclife$syncArmorToWardrobe(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        OutfitSlot outfitSlot = switch (slot) {
            case HEAD -> OutfitSlot.HEAD;
            case CHEST -> OutfitSlot.TORSO;
            case LEGS -> OutfitSlot.LEGS;
            case FEET -> OutfitSlot.FOOTWEAR;
            default -> null;
        };
        if (outfitSlot == null) return;

        ItemStack current = stack.isEmpty() ? ItemStack.EMPTY : stack;
        this.npclife$wardrobe.setOutfitStack(outfitSlot, current);
    }
}
