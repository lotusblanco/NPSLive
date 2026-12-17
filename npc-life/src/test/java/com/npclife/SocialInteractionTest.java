package com.npclife;

import com.npclife.core.Profession;
import com.npclife.economy.RecipePoolRegistry;
import com.npclife.social.interaction.OrderCatalog;
import com.npclife.social.interaction.SocialAction;
import com.npclife.social.interaction.SocialCategory;
import com.npclife.social.interaction.SocialDecision;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SocialInteractionTest {

    private static List<String> labels(SocialCategory category) {
        return SocialAction.inCategory(category).stream().map(SocialAction::labelRu).collect(Collectors.toList());
    }

    @Test
    void menuStructureMatchesSpecification() {
        assertEquals(List.of("Работа", "Дружба", "Флирт", "Доминантность"),
                java.util.Arrays.stream(SocialCategory.values()).map(SocialCategory::labelRu).toList());

        assertEquals(List.of("Заказать деталь/предмет"), labels(SocialCategory.WORK));
        assertEquals(List.of("Подарить предмет", "Поболтать / Пошутить", "Попросить еду"),
                labels(SocialCategory.FRIENDSHIP));
        assertEquals(List.of("Сделать комплимент", "Подарить предмет (романтич.)",
                "Предложить поцелуй", "Предложить снять элемент одежды"), labels(SocialCategory.FLIRT));
        assertEquals(List.of("Заставить наполнить душ", "Заставить опустошить туалет", "Потребовать предмет"),
                labels(SocialCategory.DOMINANCE));
    }

    @Test
    void actionIdsAreUniqueAndResolvable() {
        Set<String> ids = new HashSet<>();
        for (SocialAction action : SocialAction.values()) {
            assertTrue(ids.add(action.id()), "duplicate id " + action.id());
            assertEquals(action, SocialAction.fromId(action.id()));
        }
        assertNull(SocialAction.fromId("hack"));
        assertNull(SocialAction.fromId(null));
        // только «Заказать» требует выбора предмета
        assertEquals(List.of(SocialAction.ORDER_ITEM),
                java.util.Arrays.stream(SocialAction.values()).filter(SocialAction::requiresDetail).toList());
    }

    @Test
    void enemyAlwaysRefuses() {
        Random rng = new Random(1);
        for (SocialAction action : SocialAction.values()) {
            assertEquals(0, SocialDecision.acceptChancePercent(action, true, true, true, true));
            for (int i = 0; i < 500; i++) {
                assertFalse(SocialDecision.decide(action, true, true, true, true, rng));
            }
        }
    }

    @Test
    void nonEnemyChanceIsBoundedAndRespectsRelations() {
        for (SocialAction action : SocialAction.values()) {
            int stranger = SocialDecision.acceptChancePercent(action, false, false, false, false);
            int friend = SocialDecision.acceptChancePercent(action, false, true, false, false);
            int lovers = SocialDecision.acceptChancePercent(action, false, true, true, true);
            assertTrue(stranger >= 5 && lovers <= 95, action.id());
            assertTrue(friend >= stranger, action.id());
            assertTrue(lovers >= friend, action.id());
        }
        // флирт с чужим менее вероятен, чем дружеское общение; доминирование — самое трудное
        assertTrue(SocialDecision.acceptChancePercent(SocialAction.OFFER_KISS, false, false, false, false)
                < SocialDecision.acceptChancePercent(SocialAction.CHAT_JOKE, false, false, false, false));
        assertTrue(SocialDecision.acceptChancePercent(SocialAction.DEMAND_ITEM, false, false, false, false)
                < SocialDecision.acceptChancePercent(SocialAction.CHAT_JOKE, false, false, false, false));
    }

    @Test
    void decideMatchesChanceStatistically() {
        Random rng = new Random(42);
        int n = 20000;
        int accepted = 0;
        for (int i = 0; i < n; i++) {
            if (SocialDecision.decide(SocialAction.CHAT_JOKE, false, false, false, false, rng)) {
                accepted++;
            }
        }
        double observed = accepted * 100.0 / n;
        assertEquals(SocialDecision.acceptChancePercent(SocialAction.CHAT_JOKE, false, false, false, false), observed, 2.0);
    }

    @Test
    void retaliationRules() {
        assertEquals(100, SocialDecision.retaliateChancePercent(true, true, true));
        assertTrue(SocialDecision.retaliateChancePercent(false, true, false)
                < SocialDecision.retaliateChancePercent(false, false, false));
        Random rng = new Random(7);
        for (int i = 0; i < 200; i++) {
            assertTrue(SocialDecision.npcShouldRetaliate(true, false, false, rng));
        }
    }

    @Test
    void orderListIsFilteredByProfession() {
        RecipePoolRegistry registry = RecipePoolRegistry.createDefaultCanonical();

        List<OrderCatalog.Option> smith = OrderCatalog.optionsFor(Profession.BLACKSMITH, registry);
        List<OrderCatalog.Option> carpenter = OrderCatalog.optionsFor(Profession.CARPENTER, registry);
        assertFalse(smith.isEmpty());
        assertFalse(carpenter.isEmpty());

        // каждый предмет в списке действительно разрешён профессии по реестру
        for (OrderCatalog.Option o : smith) {
            assertTrue(registry.get(o.id()).orElseThrow().allowedProfessions().contains(Profession.BLACKSMITH), o.id());
            assertFalse(o.label().isBlank());
        }
        for (OrderCatalog.Option o : carpenter) {
            assertTrue(registry.get(o.id()).orElseThrow().allowedProfessions().contains(Profession.CARPENTER), o.id());
        }
        // и ничего чужого: Нож (NEW-005) — кузнеца; Верстак (MOD-005) — плотника
        Set<String> smithIds = smith.stream().map(OrderCatalog.Option::id).collect(Collectors.toSet());
        Set<String> carpenterIds = carpenter.stream().map(OrderCatalog.Option::id).collect(Collectors.toSet());
        assertTrue(smithIds.contains("NEW-005"));
        assertFalse(carpenterIds.contains("NEW-005"));
        assertTrue(carpenterIds.contains("MOD-005"));
        assertFalse(smithIds.contains("MOD-005"));
    }

    @Test
    void professionWithoutProductionHasEmptyOrderListAndPlayerGetsBaseLoot() {
        RecipePoolRegistry registry = RecipePoolRegistry.createDefaultCanonical();
        assertTrue(OrderCatalog.optionsFor(Profession.COURIER_ASSISTANT, registry).isEmpty());

        List<OrderCatalog.Option> loot = OrderCatalog.optionsFor(null, registry);
        assertEquals(OrderCatalog.basePlayerLoot(), loot);
        assertFalse(loot.isEmpty());
        assertTrue(loot.stream().anyMatch(o -> o.id().equals("minecraft:bone")));
    }

    @Test
    void orderLookupRejectsItemsOfOtherProfessions() {
        RecipePoolRegistry registry = RecipePoolRegistry.createDefaultCanonical();
        assertTrue(OrderCatalog.find(Profession.CARPENTER, registry, "MOD-005").isPresent());
        assertTrue(OrderCatalog.find(Profession.BLACKSMITH, registry, "MOD-005").isEmpty());
        assertTrue(OrderCatalog.find(Profession.BLACKSMITH, registry, "garbage").isEmpty());
        assertTrue(OrderCatalog.find(Profession.BLACKSMITH, registry, null).isEmpty());
        assertTrue(OrderCatalog.find(null, registry, "minecraft:bone").isPresent());
        assertTrue(OrderCatalog.find(null, registry, "MOD-005").isEmpty());
    }

    @Test
    void everyProfessionOptionHasReadableLabel() {
        RecipePoolRegistry registry = RecipePoolRegistry.createDefaultCanonical();
        for (Profession p : Profession.values()) {
            for (OrderCatalog.Option o : OrderCatalog.optionsFor(p, registry)) {
                assertNotNull(o.label());
                assertFalse(o.label().isBlank());
            }
        }
    }
}
