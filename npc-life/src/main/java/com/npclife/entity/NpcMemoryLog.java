package com.npclife.entity;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Компактный внутримодовый журнал ключевых событий NPC (удары от игроков, переданные предметы).
 * Сохраняется в NBT и может передаваться в контекст LLM-диалогов.
 */
public class NpcMemoryLog {
    private static final int MAX_EVENTS = 12;

    private final List<String> events = new ArrayList<>();
    private int playerHitsCount;

    public void recordPlayerHit(String playerName, float amount, long worldTime) {
        this.playerHitsCount++;
        addEvent("[" + worldTime + "] Игрок " + playerName + " ударил меня (урон: " + String.format("%.1f", amount) + ")");
    }

    public void recordItemReceived(String sourceName, String itemName, int count, long worldTime) {
        addEvent("[" + worldTime + "] Получен предмет от " + sourceName + ": " + itemName + " x" + count);
    }

    public void recordSocialInteraction(String playerName, String actionLabel, boolean accepted, long worldTime) {
        addEvent("[" + worldTime + "] Игрок " + playerName + ": «" + actionLabel + "» — я "
                + (accepted ? "согласился(ась)" : "отказал(а)"));
    }

    public void recordHitReaction(String attackerName, boolean retaliated, long worldTime) {
        addEvent("[" + worldTime + "] " + attackerName + " ударил меня — я "
                + (retaliated ? "дал(а) сдачи" : "обиделся(ась)"));
    }

    private void addEvent(String entry) {
        this.events.add(entry);
        while (this.events.size() > MAX_EVENTS) {
            this.events.remove(0);
        }
    }

    public List<String> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public int getPlayerHitsCount() {
        return playerHitsCount;
    }

    public void writeNbt(NbtCompound nbt) {
        nbt.putInt("PlayerHitsCount", this.playerHitsCount);
        NbtList list = new NbtList();
        for (String event : this.events) {
            list.add(NbtString.of(event));
        }
        nbt.put("Events", list);
    }

    public void readNbt(NbtCompound nbt) {
        this.playerHitsCount = nbt.getInt("PlayerHitsCount");
        this.events.clear();
        if (nbt.contains("Events", NbtElement.LIST_TYPE)) {
            NbtList list = nbt.getList("Events", NbtElement.STRING_TYPE);
            for (int i = 0; i < list.size(); i++) {
                this.events.add(list.getString(i));
            }
        }
    }
}
