package com.npclife.core;

import com.npclife.economy.RecipePoolRegistry;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Canonical 8 crafting professions + Elizabeth (COURIER_ASSISTANT with zero production operations).
 * <p>
 * Each profession has:
 * <ul>
 *   <li>allowed operations ({@link OperationType}) — what it can do</li>
 *   <li>allowed stations ({@link RecipePoolRegistry.StationKind}) — where it can work</li>
 *   <li>prohibited stations — where it is strictly forbidden to work</li>
 *   <li>prohibited categories — what it is strictly forbidden to produce</li>
 * </ul>
 * These rules come from the xlsx sheets Э2_3 (station access) and Э2_5 (prohibitions).
 */
public enum Profession {
    BLACKSMITH("Кузнец",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_05_SMELT_FIRE,
                    OperationType.OP_06_REPAIR
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.FURNACE,
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.ANVIL,
                    RecipePoolRegistry.StationKind.SMITHING_TABLE,
                    RecipePoolRegistry.StationKind.GRINDSTONE
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.SMOKER,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.LOOM,
                    RecipePoolRegistry.StationKind.SEWING_BENCH,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.CAULDRON,
                    RecipePoolRegistry.StationKind.SOAP_VAT
            ),
            List.of("food", "baking", "soups", "fabrics", "clothes", "furniture", "soap", "potions", "stone_blocks", "wood_blocks")
    ),
    CARPENTER("Плотник",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_05_SMELT_FIRE,
                    OperationType.OP_06_REPAIR
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.FURNACE,
                    RecipePoolRegistry.StationKind.GRINDSTONE,
                    RecipePoolRegistry.StationKind.CRAFTER
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.SMOKER,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.CAULDRON,
                    RecipePoolRegistry.StationKind.SOAP_VAT
            ),
            List.of("metal_forging", "ore_smelting", "armor", "baking", "cooking", "spinning", "tailoring", "soap_making", "potions")
    ),
    BAKER("Пекарь",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_04_COOK_FOOD
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.FURNACE,
                    RecipePoolRegistry.StationKind.CAULDRON,
                    RecipePoolRegistry.StationKind.KETTLE
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.ANVIL,
                    RecipePoolRegistry.StationKind.SMITHING_TABLE,
                    RecipePoolRegistry.StationKind.STONECUTTER,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.LOOM,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.SEWING_BENCH,
                    RecipePoolRegistry.StationKind.SOAP_VAT
            ),
            List.of("meat_dishes", "fish_dishes", "soups", "tools", "weapons", "armor", "woodworking", "soap", "stonecutting")
    ),
    COOK("Повар",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_04_COOK_FOOD,
                    OperationType.OP_06_REPAIR
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.FURNACE,
                    RecipePoolRegistry.StationKind.CAULDRON,
                    RecipePoolRegistry.StationKind.KETTLE,
                    RecipePoolRegistry.StationKind.SMOKER
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.ANVIL,
                    RecipePoolRegistry.StationKind.SMITHING_TABLE,
                    RecipePoolRegistry.StationKind.STONECUTTER,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.LOOM,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.SEWING_BENCH,
                    RecipePoolRegistry.StationKind.SOAP_VAT
            ),
            List.of("bread", "dough", "flour", "baking", "bone_meal", "tools", "blocks", "fabrics", "soap", "potions")
    ),
    SPINNER("Прядильщик",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_06_REPAIR
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.LOOM
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.FURNACE,
                    RecipePoolRegistry.StationKind.SMOKER,
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.ANVIL,
                    RecipePoolRegistry.StationKind.STONECUTTER,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.CAULDRON,
                    RecipePoolRegistry.StationKind.SOAP_VAT,
                    RecipePoolRegistry.StationKind.CRAFTER
            ),
            List.of("finished_clothes", "leather_armor", "banners", "carpets", "books", "furniture", "food", "metals", "stone", "soap")
    ),
    TAILOR("Портной",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_06_REPAIR
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.SEWING_BENCH,
                    RecipePoolRegistry.StationKind.LOOM,
                    RecipePoolRegistry.StationKind.GRINDSTONE
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.FURNACE,
                    RecipePoolRegistry.StationKind.SMOKER,
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.ANVIL,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.STONECUTTER,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.CAULDRON,
                    RecipePoolRegistry.StationKind.SOAP_VAT,
                    RecipePoolRegistry.StationKind.CRAFTER
            ),
            List.of("yarn_from_wool", "fabric_from_wool", "metal_armor", "tools", "furniture", "food", "dyes")
    ),
    MASON_CERAMIST("Каменщик и керамист",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_05_SMELT_FIRE,
                    OperationType.OP_06_REPAIR
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.FURNACE,
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.STONECUTTER,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.COMPOSTER,
                    RecipePoolRegistry.StationKind.KETTLE,
                    RecipePoolRegistry.StationKind.CAULDRON
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.SMOKER,
                    RecipePoolRegistry.StationKind.ANVIL,
                    RecipePoolRegistry.StationKind.SMITHING_TABLE,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.LOOM,
                    RecipePoolRegistry.StationKind.SEWING_BENCH,
                    RecipePoolRegistry.StationKind.SOAP_VAT,
                    RecipePoolRegistry.StationKind.CRAFTER
            ),
            List.of("ore_smelting", "metal_forging", "woodworking", "food", "textiles", "soap", "potions")
    ),
    SOAPMAKER("Мыловар",
            EnumSet.of(
                    OperationType.OP_01_CREATE,
                    OperationType.OP_02_PROCESS_RAW,
                    OperationType.OP_03_REFINE_MATERIAL,
                    OperationType.OP_05_SMELT_FIRE
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.NPC_INVENTORY_2X2,
                    RecipePoolRegistry.StationKind.WORKBENCH,
                    RecipePoolRegistry.StationKind.CAULDRON,
                    RecipePoolRegistry.StationKind.SOAP_VAT,
                    RecipePoolRegistry.StationKind.KETTLE,
                    RecipePoolRegistry.StationKind.COMPOSTER
            ),
            EnumSet.of(
                    RecipePoolRegistry.StationKind.SMOKER,
                    RecipePoolRegistry.StationKind.BLAST_FURNACE,
                    RecipePoolRegistry.StationKind.ANVIL,
                    RecipePoolRegistry.StationKind.SMITHING_TABLE,
                    RecipePoolRegistry.StationKind.STONECUTTER,
                    RecipePoolRegistry.StationKind.SPINNING_WHEEL,
                    RecipePoolRegistry.StationKind.LOOM,
                    RecipePoolRegistry.StationKind.SEWING_BENCH,
                    RecipePoolRegistry.StationKind.POTTERS_WHEEL,
                    RecipePoolRegistry.StationKind.CRAFTER
            ),
            List.of("food", "baking", "tools", "weapons", "armor", "furniture", "spinning", "tailoring_clothes", "building_blocks")
    ),
    COURIER_ASSISTANT("Посыльная и помощница",
            EnumSet.noneOf(OperationType.class),
            EnumSet.noneOf(RecipePoolRegistry.StationKind.class),
            EnumSet.allOf(RecipePoolRegistry.StationKind.class),
            List.of());

    private final String displayNameRu;
    private final Set<OperationType> allowedOperations;
    private final Set<RecipePoolRegistry.StationKind> allowedStations;
    private final Set<RecipePoolRegistry.StationKind> prohibitedStations;
    private final List<String> prohibitedCategories;

    Profession(String displayNameRu,
               Set<OperationType> allowedOperations,
               Set<RecipePoolRegistry.StationKind> allowedStations,
               Set<RecipePoolRegistry.StationKind> prohibitedStations,
               List<String> prohibitedCategories) {
        this.displayNameRu = displayNameRu;
        this.allowedOperations = EnumSet.copyOf(allowedOperations);
        this.allowedStations = EnumSet.copyOf(allowedStations);
        this.prohibitedStations = EnumSet.copyOf(prohibitedStations);
        this.prohibitedCategories = List.copyOf(prohibitedCategories);
    }

    public String displayNameRu() {
        return displayNameRu;
    }

    public boolean canCraft() {
        return this != COURIER_ASSISTANT;
    }

    public boolean canAccessWorkbench() {
        return this != COURIER_ASSISTANT;
    }

    public boolean supports(OperationType operationType) {
        return allowedOperations.contains(operationType);
    }

    /**
     * Returns the set of stations this profession is allowed to use.
     */
    public Set<RecipePoolRegistry.StationKind> allowedStations() {
        return allowedStations;
    }

    /**
     * Returns the set of stations this profession is strictly forbidden to use.
     */
    public Set<RecipePoolRegistry.StationKind> prohibitedStations() {
        return prohibitedStations;
    }

    /**
     * Returns the list of production categories this profession is strictly forbidden to produce.
     */
    public List<String> prohibitedCategories() {
        return prohibitedCategories;
    }

    /**
     * Checks whether this profession may use the given station.
     */
    public boolean canUseStation(RecipePoolRegistry.StationKind station) {
        if (station == null) {
            return false;
        }
        if (prohibitedStations.contains(station)) {
            return false;
        }
        return allowedStations.contains(station);
    }

    /**
     * Checks whether a production category is prohibited for this profession.
     */
    public boolean isCategoryProhibited(String category) {
        if (category == null || category.isBlank()) {
            return false;
        }
        return prohibitedCategories.contains(category);
    }
}
