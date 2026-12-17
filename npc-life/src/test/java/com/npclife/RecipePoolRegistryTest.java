package com.npclife;

import com.npclife.core.Profession;
import com.npclife.economy.RecipePoolRegistry;
import com.npclife.economy.RecipePoolRegistry.StationKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipePoolRegistryTest {
    @Test
    void startFromNothingChainWorksWithoutDeadlocks() {
        RecipePoolRegistry registry = RecipePoolRegistry.createDefaultCanonical();

        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.NPC_INVENTORY_2X2, "NEW-001"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.NPC_INVENTORY_2X2, "MOD-001"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.NPC_INVENTORY_2X2, "MOD-003"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.NPC_INVENTORY_2X2, "NEW-020-EARLY"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.NPC_INVENTORY_2X2, "MOD-005"));

        assertTrue(registry.canExecute(Profession.BLACKSMITH, StationKind.WORKBENCH, "NEW-005"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.WORKBENCH, "NEW-022-EARLY"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.WORKBENCH, "NEW-026-EARLY"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.WORKBENCH, "MOD-006"));
    }

    @Test
    void elizabethHasZeroCraftingAccess() {
        RecipePoolRegistry registry = RecipePoolRegistry.createDefaultCanonical();

        assertFalse(Profession.COURIER_ASSISTANT.canCraft());
        assertFalse(Profession.COURIER_ASSISTANT.canAccessWorkbench());
        assertFalse(registry.canExecute(Profession.COURIER_ASSISTANT, StationKind.WORKBENCH, "MOD-BOWL"));
    }

    @Test
    void resolved151DecisionsAndBowlAreEnforced() {
        RecipePoolRegistry registry = RecipePoolRegistry.createDefaultCanonical();

        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.WORKBENCH, "MOD-BOWL"));
        assertTrue(registry.canExecute(Profession.CARPENTER, StationKind.WORKBENCH, "NEW-052"));
        assertFalse(registry.canExecute(Profession.MASON_CERAMIST, StationKind.WORKBENCH, "NEW-052"));

        assertTrue(registry.canExecute(Profession.SOAPMAKER, StationKind.WORKBENCH, "VAN-065"));
        assertFalse(registry.canExecute(Profession.TAILOR, StationKind.WORKBENCH, "VAN-065"));

        assertTrue(registry.canExecute(Profession.BAKER, StationKind.WORKBENCH, "VAN-067"));
        assertTrue(registry.canExecute(Profession.COOK, StationKind.WORKBENCH, "VAN-067"));
    }
}
