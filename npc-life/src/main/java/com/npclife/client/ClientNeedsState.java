package com.npclife.client;

import com.npclife.needs.NeedsSyncPayload;

/**
 * Клиентское состояние шкал потребностей игрока для отрисовки HUD.
 */
public final class ClientNeedsState {
    private static float thirst = 100.0F;
    private static float bladder = 0.0F;
    private static float hygiene = 100.0F;
    private static float temperature = 0.0F;

    private ClientNeedsState() {
    }

    public static void update(NeedsSyncPayload payload) {
        thirst = payload.thirst();
        bladder = payload.bladder();
        hygiene = payload.hygiene();
        temperature = payload.temperature();
    }

    public static float getThirst() {
        return thirst;
    }

    public static float getBladder() {
        return bladder;
    }

    public static float getHygiene() {
        return hygiene;
    }

    public static float getTemperature() {
        return temperature;
    }
}
