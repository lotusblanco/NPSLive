package com.npclife.wardrobe;

public interface ModClothingItem {
    OutfitSlot getOutfitSlot();

    default boolean isTwoSlotDressOrJumpsuit() {
        return false;
    }

    default boolean isOuterwearLayer() {
        return false;
    }
}
