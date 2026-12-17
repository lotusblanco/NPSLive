package com.npclife;

import com.npclife.wardrobe.OutfitItemSnapshot;
import com.npclife.wardrobe.OutfitLayerValidator;
import com.npclife.wardrobe.OutfitSlot;
import com.npclife.wardrobe.TemporaryOutfitState;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OutfitLayerValidatorTest {
    @Test
    void enforcesPhysicalRemovalOrderAndTwoSlotDress() {
        Map<OutfitSlot, OutfitItemSnapshot> equipped = new EnumMap<>(OutfitSlot.class);
        OutfitItemSnapshot bra = sample("CLO-045", false);
        OutfitItemSnapshot dress = sample("CLO-033", true);
        OutfitItemSnapshot trousers = sample("CLO-022", false);

        assertTrue(OutfitLayerValidator.canEquip(equipped, OutfitSlot.BRA, bra));
        equipped.put(OutfitSlot.BRA, bra);

        assertTrue(OutfitLayerValidator.canEquip(equipped, OutfitSlot.TORSO, dress));
        equipped.put(OutfitSlot.TORSO, dress);

        assertFalse(OutfitLayerValidator.canEquip(equipped, OutfitSlot.LEGS, trousers));
        assertFalse(OutfitLayerValidator.canRemove(equipped, OutfitSlot.BRA));

        equipped.remove(OutfitSlot.TORSO);
        assertTrue(OutfitLayerValidator.canRemove(equipped, OutfitSlot.BRA));
    }

    @Test
    void temporaryOutfitStateRejectsDuplicates() {
        TemporaryOutfitState state = new TemporaryOutfitState(TemporaryOutfitState.Reason.SHOWER);
        OutfitItemSnapshot item = sample("CLO-033", true);

        state.storeMainSlot(OutfitSlot.TORSO, item);
        assertThrows(IllegalStateException.class, () -> state.storeMainSlot(OutfitSlot.LEGS, item));
    }

    private static OutfitItemSnapshot sample(String id, boolean twoSlot) {
        return new OutfitItemSnapshot(
                UUID.randomUUID(), id, "DYE-001", 100, 100, 0,
                UUID.randomUUID(), twoSlot, false, false, Map.of()
        );
    }
}
