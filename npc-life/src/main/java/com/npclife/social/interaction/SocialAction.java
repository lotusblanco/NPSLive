package com.npclife.social.interaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Действия второго уровня социального меню.
 * <p>
 * ВАЖНО: на данном этапе все действия — UI-заглушки. Они проходят полный цикл
 * «запрос → ответ 1. Согласиться / 2. Отказать → результат», но не запускают никаких
 * игровых процессов (выдача предметов, крафт, одежда, душ, туалет). Код исполнения
 * подключается позже в {@code SocialInteractionService#onResolved}.
 */
public enum SocialAction {
    ORDER_ITEM(SocialCategory.WORK, "order_item", "Заказать деталь/предмет", true),

    GIVE_ITEM(SocialCategory.FRIENDSHIP, "give_item", "Подарить предмет", false),
    CHAT_JOKE(SocialCategory.FRIENDSHIP, "chat_joke", "Поболтать / Пошутить", false),
    ASK_FOOD(SocialCategory.FRIENDSHIP, "ask_food", "Попросить еду", false),

    COMPLIMENT(SocialCategory.FLIRT, "compliment", "Сделать комплимент", false),
    GIVE_ITEM_ROMANTIC(SocialCategory.FLIRT, "give_item_romantic", "Подарить предмет (романтич.)", false),
    OFFER_KISS(SocialCategory.FLIRT, "offer_kiss", "Предложить поцелуй", false),
    OFFER_UNDRESS(SocialCategory.FLIRT, "offer_undress", "Предложить снять элемент одежды", false),

    FORCE_FILL_SHOWER(SocialCategory.DOMINANCE, "force_fill_shower", "Заставить наполнить душ", false),
    FORCE_EMPTY_TOILET(SocialCategory.DOMINANCE, "force_empty_toilet", "Заставить опустошить туалет", false),
    DEMAND_ITEM(SocialCategory.DOMINANCE, "demand_item", "Потребовать предмет", false);

    private final SocialCategory category;
    private final String id;
    private final String labelRu;
    private final boolean requiresDetail;

    SocialAction(SocialCategory category, String id, String labelRu, boolean requiresDetail) {
        this.category = category;
        this.id = id;
        this.labelRu = labelRu;
        this.requiresDetail = requiresDetail;
    }

    public SocialCategory category() {
        return category;
    }

    public String id() {
        return id;
    }

    public String labelRu() {
        return labelRu;
    }

    /** true, если перед запросом нужно выбрать конкретный предмет из списка заказа. */
    public boolean requiresDetail() {
        return requiresDetail;
    }

    public static SocialAction fromId(String id) {
        if (id == null) {
            return null;
        }
        for (SocialAction action : values()) {
            if (action.id.equals(id)) {
                return action;
            }
        }
        return null;
    }

    public static List<SocialAction> inCategory(SocialCategory category) {
        List<SocialAction> result = new ArrayList<>();
        for (SocialAction action : values()) {
            if (action.category == category) {
                result.add(action);
            }
        }
        return result;
    }
}
