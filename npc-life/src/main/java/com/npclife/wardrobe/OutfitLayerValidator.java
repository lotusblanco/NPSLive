package com.npclife.wardrobe;

import java.util.Map;

/**
 * Validates physical layer ordering and slot compatibility rules from Э3_Outfit_Behavior:
 * - Cannot remove BRA while TORSO is covered.
 * - Cannot remove UNDERWEAR while LEGS is covered.
 * - Cannot remove SOCKS while FOOTWEAR is equipped.
 * - Two-slot dresses/jumpsuits occupy both TORSO and LEGS simultaneously.
 */
public final class OutfitLayerValidator {
    private OutfitLayerValidator() {
    }

    public static boolean canEquip(Map<OutfitSlot, OutfitItemSnapshot> equipped, OutfitSlot targetSlot, OutfitItemSnapshot candidate) {
        if (candidate == null) return false;
        if (candidate.twoSlotDressOrJumpsuit()) {
            return targetSlot == OutfitSlot.TORSO
                    && !equipped.containsKey(OutfitSlot.TORSO)
                    && !equipped.containsKey(OutfitSlot.LEGS);
        }
        if ((targetSlot == OutfitSlot.TORSO || targetSlot == OutfitSlot.LEGS)) {
            OutfitItemSnapshot torso = equipped.get(OutfitSlot.TORSO);
            if (torso != null && torso.twoSlotDressOrJumpsuit()) {
                return false;
            }
        }
        return !equipped.containsKey(targetSlot);
    }

    public static boolean canRemove(Map<OutfitSlot, OutfitItemSnapshot> equipped, OutfitSlot targetSlot) {
        if (!equipped.containsKey(targetSlot)) {
            return false;
        }
        return switch (targetSlot) {
            case BRA -> !equipped.containsKey(OutfitSlot.TORSO);
            case UNDERWEAR -> {
                if (equipped.containsKey(OutfitSlot.LEGS)) {
                    yield false;
                }
                OutfitItemSnapshot torso = equipped.get(OutfitSlot.TORSO);
                yield torso == null || !torso.twoSlotDressOrJumpsuit();
            }
            case SOCKS -> !equipped.containsKey(OutfitSlot.FOOTWEAR);
            default -> true;
        };
    }
}
