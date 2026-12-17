package com.npclife.wardrobe;

/**
 * Eight core equipment slots (Stage 3 / Outfit_Behavior).
 * Underwear and socks slots are optional per NPC habits.
 */
public enum OutfitSlot {
    HEAD(false),
    TORSO(false),
    LEGS(false),
    FOOTWEAR(false),
    HEADWEAR(true),
    BRA(true),
    UNDERWEAR(true),
    SOCKS(true);

    private final boolean optional;

    OutfitSlot(boolean optional) {
        this.optional = optional;
    }

    public boolean isOptional() {
        return optional;
    }
}
