package com.npclife.wardrobe;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryEntry;

/**
 * Базовый класс предметов одежды NPC Life.
 * Расширяет {@link ArmorItem}, чтобы одежду можно было экипировать в классические ячейки брони
 * (голова, туловище, ноги, стопы), и реализует {@link ModClothingItem} для интеграции с гардеробом.
 */
public class ClothingItem extends ArmorItem implements ModClothingItem {
    private final OutfitSlot outfitSlot;

    public ClothingItem(EquipmentSlot slot, OutfitSlot outfitSlot, Item.Settings settings) {
        this(ArmorMaterials.LEATHER, slot, outfitSlot, settings);
    }

    public ClothingItem(RegistryEntry<ArmorMaterial> material, EquipmentSlot slot, OutfitSlot outfitSlot, Item.Settings settings) {
        super(material, slot, settings);
        this.outfitSlot = outfitSlot;
    }

    @Override
    public OutfitSlot getOutfitSlot() {
        return outfitSlot;
    }
}
