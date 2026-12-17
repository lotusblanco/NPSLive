package com.npclife.needs;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Таблица теплоотдачи и слотов одежды: сколько единиц тепла каждый предмет добавляет к 0 (голый вне помещения).
 */
public final class ClothingWarmthRegistry {
    private static final Map<String, Float> PATH_WARMTH = new HashMap<>();
    private static final Map<String, EquipmentSlot> PATH_SLOTS = new HashMap<>();

    static {
        // HEAD
        register(EquipmentSlot.HEAD, 0.25F, "headband_cloth", "head_ribbon_bow", "festive_hat_wreath");
        register(EquipmentSlot.HEAD, 0.5F, "hat_straw", "hat_wide_brim", "cap", "bandana");
        register(EquipmentSlot.HEAD, 1.0F, "hat_regular", "beret", "headscarf", "work_cap");
        register(EquipmentSlot.HEAD, 1.5F, "hood", "beanie_knitted");
        register(EquipmentSlot.HEAD, 3.0F, "winter_hat");

        // CHEST
        register(EquipmentSlot.CHEST, 0.25F, "bra_classic", "bra_sports", "bra_soft", "bra_lace", "bra_simple_tie");
        register(EquipmentSlot.CHEST, 0.5F, "tshirt", "tank_top", "summer_sundress");
        register(EquipmentSlot.CHEST, 1.0F,
                "shirt_everyday", "shirt_work", "shirt_festive", "tunic",
                "blouse", "festive_blouse", "corset", "vest_everyday", "vest_work",
                "dress_everyday", "dress_festive", "household_apron", "bathrobe"
        );
        register(EquipmentSlot.CHEST, 1.5F, "knitted_cardigan", "poncho", "leather_work_apron", "work_coveralls");
        register(EquipmentSlot.CHEST, 2.5F, "warm_sweater", "leather_jacket", "travel_cloak");
        register(EquipmentSlot.CHEST, 3.5F, "insulated_jacket");
        register(EquipmentSlot.CHEST, 4.0F, "winter_coat");

        // LEGS
        register(EquipmentSlot.LEGS, 0.25F,
                "briefs_classic", "briefs_boyshorts", "briefs_fitted", "briefs_loose",
                "briefs_high_waist", "briefs_low_waist", "briefs_sports",
                "briefs_mens_classic", "briefs_mens_boxers_loose", "briefs_mens_boxers_fitted"
        );
        register(EquipmentSlot.LEGS, 0.5F, "shorts", "skirt_short");
        register(EquipmentSlot.LEGS, 1.0F,
                "trousers_everyday", "trousers_work", "trousers_slim", "trousers_wide",
                "home_pants", "skirt_classic", "skirt_long"
        );
        register(EquipmentSlot.LEGS, 2.5F, "thermal_longjohns");

        // FEET
        register(EquipmentSlot.FEET, 0.25F, "socks_simple", "socks_short", "stockings", "slippers", "sandals");
        register(EquipmentSlot.FEET, 0.5F, "shoes_everyday", "shoes_festive");
        register(EquipmentSlot.FEET, 1.0F, "socks_knee_high");
        register(EquipmentSlot.FEET, 1.5F, "ankle_boots", "leather_boots", "work_boots", "socks_warm");
        register(EquipmentSlot.FEET, 2.5F, "tall_boots");
    }

    private ClothingWarmthRegistry() {
    }

    private static void register(EquipmentSlot slot, float warmth, String... paths) {
        for (String path : paths) {
            PATH_WARMTH.put(path, warmth);
            PATH_SLOTS.put(path, slot);
        }
    }

    /**
     * Возвращает количество тепла, которое даёт конкретный предмет (0.0F, если не одежда).
     */
    public static float getWarmth(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0.0F;
        }
        Item item = stack.getItem();
        Identifier id = Registries.ITEM.getId(item);
        if ("npclife".equals(id.getNamespace())) {
            Float custom = PATH_WARMTH.get(id.getPath());
            if (custom != null) {
                return custom;
            }
        }
        if (item instanceof ArmorItem armor) {
            if (armor.getMaterial().matches(ArmorMaterials.LEATHER)) {
                return 1.5F;
            }
            return 1.0F;
        }
        return 0.0F;
    }

    /**
     * Возвращает слот экипировки для предмета одежды (null, если предмет не является одеждой/бронёй).
     */
    public static EquipmentSlot getSlotFor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Item item = stack.getItem();
        Identifier id = Registries.ITEM.getId(item);
        if ("npclife".equals(id.getNamespace())) {
            EquipmentSlot slot = PATH_SLOTS.get(id.getPath());
            if (slot != null) {
                return slot;
            }
        }
        if (item instanceof ArmorItem armor) {
            return armor.getSlotType();
        }
        return null;
    }

    /**
     * Суммирует тепло от всей надетой на сущность экипировки (слоты брони).
     */
    public static float computeWornWarmth(LivingEntity entity) {
        float total = 0.0F;
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        }) {
            total += getWarmth(entity.getEquippedStack(slot));
        }
        return total;
    }
}
