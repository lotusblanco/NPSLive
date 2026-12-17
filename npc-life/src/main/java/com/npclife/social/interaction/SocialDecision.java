package com.npclife.social.interaction;

import java.util.random.RandomGenerator;

/**
 * Серверная ЗАГЛУШКА решений NPC (без LLM и без игровых последствий).
 * Чистая логика без зависимостей от Minecraft — удобно тестировать.
 */
public final class SocialDecision {
    private SocialDecision() {
    }

    /**
     * Шанс согласия NPC (0..95) на социальное действие игрока.
     * Враг -> всегда 0. Иначе база 50% с поправками на отношения и категорию.
     */
    public static int acceptChancePercent(SocialAction action, boolean enemy, boolean friend,
                                          boolean close, boolean inRelationship) {
        if (enemy) {
            return 0;
        }
        int chance = 50;
        if (friend) {
            chance += 15;
        }
        if (close) {
            chance += 15;
        }
        if (inRelationship) {
            chance += 10;
        }
        switch (action.category()) {
            case WORK -> chance += 10;
            case FLIRT -> {
                if (!friend && !close && !inRelationship) {
                    chance -= 20;
                }
            }
            case DOMINANCE -> chance -= 25;
            default -> {
            }
        }
        return Math.max(5, Math.min(95, chance));
    }

    public static boolean decide(SocialAction action, boolean enemy, boolean friend,
                                 boolean close, boolean inRelationship, RandomGenerator rng) {
        int chance = acceptChancePercent(action, enemy, friend, close, inRelationship);
        return chance > 0 && rng.nextInt(100) < chance;
    }

    /**
     * Шанс, что NPC ответит ударом на удар (иначе — «обидится», +1 к враждебности).
     * Враг -> всегда сдачи; Друг/Близкие -> редко; иначе 40%.
     */
    public static int retaliateChancePercent(boolean enemy, boolean friend, boolean close) {
        if (enemy) {
            return 100;
        }
        if (friend || close) {
            return 15;
        }
        return 40;
    }

    public static boolean npcShouldRetaliate(boolean enemy, boolean friend, boolean close, RandomGenerator rng) {
        return rng.nextInt(100) < retaliateChancePercent(enemy, friend, close);
    }
}
