package com.npclife.wardrobe;

import java.util.Map;
import java.util.UUID;

/**
 * Immutable metadata snapshot of an equipped clothing/accessory item.
 * Guarantees preservation of color, durability, owner, and two-slot status across TemporaryOutfitState transfers.
 */
public record OutfitItemSnapshot(
        UUID instanceId,
        String itemId,
        String colorCode,
        int durability,
        int maxDurability,
        int dirtLevel,
        UUID ownerUuid,
        boolean twoSlotDressOrJumpsuit,
        boolean outerwearLayer,
        boolean ironed,
        Map<String, String> tags
) {
}
