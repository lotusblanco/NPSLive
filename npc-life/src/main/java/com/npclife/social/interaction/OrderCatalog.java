package com.npclife.social.interaction;

import com.npclife.core.Profession;
import com.npclife.economy.RecipePoolRegistry;
import com.npclife.registry.NpcLifeCatalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Список «Заказать деталь/предмет»:
 * для NPC — только то, что производит его профессия (по RecipePoolRegistry);
 * для игрока — базовый список добычи (дроп мирных мобов из DESIGN_DECISIONS.md, п.5).
 */
public final class OrderCatalog {
    public record Option(String id, String label) {
    }

    private static final List<Option> BASE_LOOT = List.of(
            new Option("minecraft:bone", "Кость"),
            new Option("minecraft:slime_ball", "Слизь"),
            new Option("minecraft:gunpowder", "Порох"),
            new Option("minecraft:phantom_membrane", "Мембрана фантома"),
            new Option("minecraft:spider_eye", "Паучий глаз"),
            new Option("minecraft:string", "Нить"),
            new Option("minecraft:carrot", "Морковь"),
            new Option("minecraft:potato", "Картофель"),
            new Option("minecraft:rotten_flesh", "Гнилая плоть"),
            new Option("minecraft:prismarine_shard", "Призмариновый осколок"),
            new Option("minecraft:prismarine_crystals", "Призмариновые кристаллы"),
            new Option("minecraft:wet_sponge", "Мокрая губка"),
            new Option("minecraft:nautilus_shell", "Раковина наутилуса"),
            new Option("minecraft:glowstone_dust", "Светокаменная пыль")
    );

    /** Названия рецептов, которых нет в NpcLifeCatalog (взяты из docs/DESIGN_DECISIONS.md). */
    private static final Map<String, String> FALLBACK_LABELS = Map.ofEntries(
            Map.entry("NEW-020", "Штифты"),
            Map.entry("NEW-020-EARLY", "Штифты"),
            Map.entry("MOD-005", "Верстак"),
            Map.entry("NEW-022", "Тонкие доски"),
            Map.entry("NEW-022-EARLY", "Тонкие доски"),
            Map.entry("NEW-026", "Деревянные крепления"),
            Map.entry("NEW-026-EARLY", "Деревянные крепления"),
            Map.entry("NEW-052", "Туалет (деревянный ящик)"),
            Map.entry("MOD-BOWL", "Миска"),
            Map.entry("MOD-042", "Кровать"),
            Map.entry("DOM-035", "Матрас"),
            Map.entry("VAN-046", "Факелы"),
            Map.entry("VAN-065", "Книга и перо"),
            Map.entry("VAN-067", "Сахар"),
            Map.entry("VAN-070", "Костная мука"),
            Map.entry("VAN-071", "Огниво")
    );

    private OrderCatalog() {
    }

    public static List<Option> basePlayerLoot() {
        return BASE_LOOT;
    }

    /**
     * @param profession профессия NPC, либо {@code null}, если цель — игрок
     */
    public static List<Option> optionsFor(Profession profession, RecipePoolRegistry registry) {
        if (profession == null) {
            return BASE_LOOT;
        }
        if (registry == null || !profession.canCraft()) {
            return List.of();
        }
        List<Option> options = new ArrayList<>();
        java.util.Set<String> seenLabels = new java.util.HashSet<>();
        for (RecipePoolRegistry.Entry entry : registry.entriesFor(profession)) {
            String label = labelFor(entry.id());
            // «NEW-020» и «NEW-020-EARLY» — один и тот же предмет, не показываем дубль
            if (seenLabels.add(label)) {
                options.add(new Option(entry.id(), label));
            }
        }
        return List.copyOf(options);
    }

    public static Optional<Option> find(Profession profession, RecipePoolRegistry registry, String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (Option option : optionsFor(profession, registry)) {
            if (option.id().equals(id)) {
                return Optional.of(option);
            }
        }
        return Optional.empty();
    }

    static String labelFor(String recipeId) {
        Optional<NpcLifeCatalog.Entry> catalogEntry = NpcLifeCatalog.findByCanonicalId(recipeId);
        if (catalogEntry.isPresent()) {
            return catalogEntry.get().nameRu();
        }
        String fallback = FALLBACK_LABELS.get(recipeId);
        return fallback != null ? fallback : "Рецепт " + recipeId;
    }
}
