package com.npclife.social.interaction;

/**
 * Четыре категории социального меню (первый уровень).
 */
public enum SocialCategory {
    WORK("work", "Работа"),
    FRIENDSHIP("friendship", "Дружба"),
    FLIRT("flirt", "Флирт"),
    DOMINANCE("dominance", "Доминантность");

    private final String id;
    private final String labelRu;

    SocialCategory(String id, String labelRu) {
        this.id = id;
        this.labelRu = labelRu;
    }

    public String id() {
        return id;
    }

    public String labelRu() {
        return labelRu;
    }
}
