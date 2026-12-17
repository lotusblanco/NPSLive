package com.npclife.economy;

import com.npclife.core.OperationType;
import com.npclife.core.Profession;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Enforces the 3-level recipe access gate (Profession -> OperationType -> RecipePool)
 * including the approved start-from-nothing 2x2 recipes and resolved 15.1_4 rules.
 */
public final class RecipePoolRegistry {
    public enum StationKind {
        NPC_INVENTORY_2X2,
        WORKBENCH,
        FURNACE,
        SMOKER,
        BLAST_FURNACE,
        ANVIL,
        SMITHING_TABLE,
        STONECUTTER,
        POTTERS_WHEEL,
        SPINNING_WHEEL,
        LOOM,
        SEWING_BENCH,
        SOAP_VAT,
        CAULDRON,
        GRINDSTONE,
        COMPOSTER,
        KETTLE,
        CRAFTER
    }

    public record Entry(
            String id,
            OperationType operationType,
            Set<StationKind> allowedStations,
            Set<Profession> allowedProfessions
    ) {
    }

    private final Map<String, Entry> entries = new HashMap<>();

    public static RecipePoolRegistry createDefaultCanonical() {
        RecipePoolRegistry registry = new RecipePoolRegistry();

        // Start-from-nothing 2x2 bootstrap chain (only these are allowed in NPC_INVENTORY_2X2)
        registry.register("NEW-001", OperationType.OP_02_PROCESS_RAW,
                EnumSet.of(StationKind.NPC_INVENTORY_2X2, StationKind.WORKBENCH),
                EnumSet.of(Profession.MASON_CERAMIST, Profession.CARPENTER));
        registry.register("MOD-001", OperationType.OP_02_PROCESS_RAW,
                EnumSet.of(StationKind.NPC_INVENTORY_2X2, StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("MOD-003", OperationType.OP_02_PROCESS_RAW,
                EnumSet.of(StationKind.NPC_INVENTORY_2X2, StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("NEW-020-EARLY", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.NPC_INVENTORY_2X2, StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("MOD-005", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.NPC_INVENTORY_2X2, StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));

        // Early post-workbench wooden tool chain (without iron saw)
        registry.register("NEW-005", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.BLACKSMITH));
        registry.register("NEW-022-EARLY", OperationType.OP_02_PROCESS_RAW,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("NEW-026-EARLY", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("MOD-006", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));

        // Canonical additions & 15.1_4 resolved entries
        registry.register("MOD-BOWL", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("NEW-052", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("MOD-042", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("DOM-035", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.SEWING_BENCH),
                EnumSet.of(Profession.TAILOR));
        registry.register("VAN-046", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.CARPENTER));
        registry.register("VAN-065", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.SOAPMAKER));
        registry.register("VAN-067", OperationType.OP_02_PROCESS_RAW,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.BAKER, Profession.COOK));
        registry.register("VAN-070", OperationType.OP_02_PROCESS_RAW,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.BAKER, Profession.SOAPMAKER, Profession.COOK));
        registry.register("VAN-071", OperationType.OP_01_CREATE,
                EnumSet.of(StationKind.WORKBENCH),
                EnumSet.of(Profession.BLACKSMITH));

        return registry;
    }

    public void register(String id, OperationType operationType, Set<StationKind> stations, Set<Profession> professions) {
        entries.put(id, new Entry(id, operationType, EnumSet.copyOf(stations), EnumSet.copyOf(professions)));
    }

    /**
     * Все рецепты, доступные профессии (по таблице допуска), отсортированные по id.
     */
    public java.util.List<Entry> entriesFor(Profession profession) {
        java.util.List<Entry> result = new java.util.ArrayList<>();
        if (profession == null || !profession.canCraft()) {
            return result;
        }
        for (Entry entry : entries.values()) {
            if (entry.allowedProfessions().contains(profession) && profession.supports(entry.operationType())) {
                result.add(entry);
            }
        }
        result.sort(java.util.Comparator.comparing(Entry::id));
        return result;
    }

    public Optional<Entry> get(String id) {
        return Optional.ofNullable(entries.get(id));
    }

    public boolean canExecute(Profession profession, StationKind station, String recipeId) {
        if (profession == null || !profession.canCraft()) {
            return false;
        }
        Entry entry = entries.get(recipeId);
        if (entry == null) {
            return false;
        }
        return profession.supports(entry.operationType())
                && entry.allowedStations().contains(station)
                && entry.allowedProfessions().contains(profession);
    }
}
