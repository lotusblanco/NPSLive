package com.npclife.wardrobe;

import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.Locale;

public final class WardrobeSlotMatcher {
    private WardrobeSlotMatcher() {}

    public static boolean matchesOutfitSlot(ItemStack stack, OutfitSlot slot) {
        if (stack.isEmpty()) return false;

        if (stack.getItem() instanceof ModClothingItem clothingItem) {
            return clothingItem.getOutfitSlot() == slot;
        }

        Identifier tagId = Identifier.of("npclife", "outfit/" + slot.name().toLowerCase(Locale.ROOT));
        if (stack.isIn(TagKey.of(Registries.ITEM.getKey(), tagId))) {
            return true;
        }

        Identifier itemId = Registries.ITEM.getId(stack.getItem());
        if (!"npclife".equals(itemId.getNamespace())) {
            return false;
        }
        String path = itemId.getPath().toLowerCase(Locale.ROOT);
        return switch (slot) {
            case HEAD -> path.contains("hat") || path.contains("cap") || path.contains("hood") || path.contains("helmet") || path.contains("scarf_head");
            case HEADWEAR -> path.contains("headband") || path.contains("crown") || path.contains("veil") || path.contains("kerchief");
            case TORSO -> path.contains("shirt") || path.contains("tunic") || path.contains("coat") || path.contains("jacket") || path.contains("dress") || path.contains("blouse") || path.contains("vest") || path.contains("apron") || path.contains("sweater");
            case BRA -> path.contains("bra") || path.contains("chemise") || path.contains("undershirt");
            case LEGS -> path.contains("pants") || path.contains("trousers") || path.contains("skirt") || path.contains("shorts") || path.contains("leggings") || path.contains("breeches");
            case UNDERWEAR -> path.contains("underwear") || path.contains("underpants") || path.contains("briefs") || path.contains("panties");
            case SOCKS -> path.contains("socks") || path.contains("stockings") || path.contains("tights");
            case FOOTWEAR -> path.contains("boots") || path.contains("shoes") || path.contains("sandals") || path.contains("slippers") || path.contains("clog");
        };
    }

    public static boolean matchesAccessoryGroup(ItemStack stack, AccessoryGroup group) {
        if (stack.isEmpty()) return false;

        if (stack.getItem() instanceof ModAccessoryItem accessoryItem) {
            return accessoryItem.getAccessoryGroup() == group;
        }

        Identifier tagId = Identifier.of("npclife", "accessory/" + group.name().toLowerCase(Locale.ROOT));
        if (stack.isIn(TagKey.of(Registries.ITEM.getKey(), tagId))) {
            return true;
        }

        Identifier itemId = Registries.ITEM.getId(stack.getItem());
        if (!"npclife".equals(itemId.getNamespace())) {
            return false;
        }
        String path = itemId.getPath().toLowerCase(Locale.ROOT);
        return switch (group) {
            case FACE_EYES -> path.contains("glasses") || path.contains("goggles") || path.contains("mask") || path.contains("monocle");
            case NECK_CHEST -> path.contains("necklace") || path.contains("amulet") || path.contains("scarf") || path.contains("tie") || path.contains("pendant") || path.contains("brooch");
            case HAIR_EARS -> path.contains("earring") || path.contains("hairpin") || path.contains("clip") || path.contains("ribbon");
            case WRIST_HANDS -> path.contains("gloves") || path.contains("bracelet") || path.contains("ring") || path.contains("watch") || path.contains("cuff");
            case WAIST_BAG -> path.contains("belt") || path.contains("pouch") || path.contains("bag") || path.contains("satchel") || path.contains("purse");
        };
    }
}
