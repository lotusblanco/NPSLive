package com.npclife.core;

import java.util.Locale;

/**
 * Canonical 9 NPC residents of the settlement with their locked DominanceDrive scores.
 */
public enum NpcCharacterId {
    KWAME("Кваме", Profession.BLACKSMITH, 86, true),
    CHIRRE("Чирре", Profession.CARPENTER, 73, true),
    KOFI("Кофи", Profession.BAKER, 65, true),
    SEFUR("Сефур", Profession.COOK, 79, true),
    JABARI("Джабари", Profession.SPINNER, 69, true),
    TAYE("Тайе", Profession.TAILOR, 94, true),
    ADEWALE("Адевале", Profession.MASON_CERAMIST, 83, true),
    ABARAK("Абарак", Profession.SOAPMAKER, 76, true),
    ELIZABETH("Элизабет", Profession.COURIER_ASSISTANT, null, false);

    private final String displayNameRu;
    private final Profession profession;
    private final Integer dominanceDrive;
    private final boolean nameHiddenAtStart;

    NpcCharacterId(String displayNameRu, Profession profession, Integer dominanceDrive, boolean nameHiddenAtStart) {
        this.displayNameRu = displayNameRu;
        this.profession = profession;
        this.dominanceDrive = dominanceDrive;
        this.nameHiddenAtStart = nameHiddenAtStart;
    }

    public String displayNameRu() {
        return displayNameRu;
    }

    /**
     * Имя файла скина без расширения: {@code assets/npclife/textures/entity/npc/<textureId>.png}.
     * Совпадает с вводом в команде {@code /npclife summon <id>} (kwame, chirre, ..., elizabeth).
     */
    public String textureId() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Profession profession() {
        return profession;
    }

    public Integer dominanceDrive() {
        return dominanceDrive;
    }

    public boolean isNameHiddenAtStart() {
        return nameHiddenAtStart;
    }
}
