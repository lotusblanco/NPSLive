package com.npclife.wardrobe;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Atomic snapshot buffer for temporarily removed clothing during Shower (NEW-053),
 * Toilet (NEW-052), and IntimacyActive. Prevents item loss, duplication, or metadata reset.
 */
public final class TemporaryOutfitState {
    public enum Reason {
        SHOWER,
        TOILET,
        INTIMACY_ACTIVE
    }

    private final Reason reason;
    private final Map<OutfitSlot, OutfitItemSnapshot> mainSlots = new EnumMap<>(OutfitSlot.class);
    private final Map<AccessoryGroup, OutfitItemSnapshot> accessories = new EnumMap<>(AccessoryGroup.class);
    private final Set<UUID> trackedInstanceIds = new HashSet<>();

    public TemporaryOutfitState(Reason reason) {
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }

    public void storeMainSlot(OutfitSlot slot, OutfitItemSnapshot item) {
        if (item == null) return;
        if (!trackedInstanceIds.add(item.instanceId())) {
            throw new IllegalStateException("Anti-duplication guard: item already in TemporaryOutfitState: " + item.instanceId());
        }
        mainSlots.put(slot, item);
    }

    public void storeAccessory(AccessoryGroup group, OutfitItemSnapshot item) {
        if (item == null) return;
        if (!trackedInstanceIds.add(item.instanceId())) {
            throw new IllegalStateException("Anti-duplication guard: accessory already in TemporaryOutfitState: " + item.instanceId());
        }
        accessories.put(group, item);
    }

    public Map<OutfitSlot, OutfitItemSnapshot> mainSlots() {
        return Collections.unmodifiableMap(mainSlots);
    }

    public Map<AccessoryGroup, OutfitItemSnapshot> accessories() {
        return Collections.unmodifiableMap(accessories);
    }

    public void clear() {
        mainSlots.clear();
        accessories.clear();
        trackedInstanceIds.clear();
    }

    public boolean isEmpty() {
        return mainSlots.isEmpty() && accessories.isEmpty();
    }
}
