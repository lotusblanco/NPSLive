package com.npclife.client;

import com.npclife.needs.TemperatureCalculator;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.MathHelper;

/**
 * Панель потребностей (Жажда, Туалет, Чистота) в левом верхнем углу
 * и двусторонняя шкала температуры (-10..+10) над XP-баром.
 */
public final class NeedsHudOverlay {
    private static final int BAR_WIDTH = 64;
    private static final int BAR_HEIGHT = 6;

    private NeedsHudOverlay() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(NeedsHudOverlay::render);
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        int x = 8;
        int y = 8;

        context.fill(x - 4, y - 4, x + 124, y + 41, 0x77000000);

        drawBar(context, client, "Жажда", ClientNeedsState.getThirst(), x, y,
                ClientNeedsState.getThirst() <= 20.0F ? 0xFFE53935 : 0xFF29B6F6);

        drawBar(context, client, "Туалет", ClientNeedsState.getBladder(), x, y + 13,
                ClientNeedsState.getBladder() >= 80.0F ? 0xFFE53935 : 0xFFFFCA28);

        drawBar(context, client, "Чистота", ClientNeedsState.getHygiene(), x, y + 26,
                ClientNeedsState.getHygiene() <= 20.0F ? 0xFF8D6E63 : 0xFF66BB6A);

        renderTemperatureAboveXpBar(context);
    }

    /**
     * Рисует полоску температуры прямо над XP-баром:
     * центр = 0, влево уходит холод (синий), вправо уходит жара (оранжево-красный).
     */
    private static void renderTemperatureAboveXpBar(DrawContext context) {
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int barWidth = 182;
        int halfWidth = barWidth / 2;
        int barX = screenWidth / 2 - halfWidth;
        int barY = screenHeight - 35;
        int barHeight = 3;

        // Фон полоски
        context.fill(barX, barY, barX + barWidth, barY + barHeight, 0xAA181818);

        float temp = MathHelper.clamp(ClientNeedsState.getTemperature(),
                TemperatureCalculator.MIN_TEMP, TemperatureCalculator.MAX_TEMP);
        int centerX = barX + halfWidth;

        if (temp < -0.1F) {
            float ratio = Math.abs(temp) / Math.abs(TemperatureCalculator.MIN_TEMP);
            int fill = Math.max(1, Math.round(ratio * halfWidth));
            int color = temp <= -9.5F ? 0xFF1E88E5 : 0xFF42A5F5;
            context.fill(centerX - fill, barY, centerX, barY + barHeight, color);
        } else if (temp > 0.1F) {
            float ratio = temp / TemperatureCalculator.MAX_TEMP;
            int fill = Math.max(1, Math.round(ratio * halfWidth));
            int color = temp >= 9.5F ? 0xFFE53935 : 0xFFFF7043;
            context.fill(centerX, barY, centerX + fill, barY + barHeight, color);
        }

        // Центральная метка нуля (0)
        context.fill(centerX - 1, barY - 1, centerX + 1, barY + barHeight + 1, 0xFFFFFFFF);
    }

    private static void drawBar(DrawContext context, MinecraftClient client, String label, float value, int x, int y, int color) {
        context.drawText(client.textRenderer, label, x, y, 0xFFFFFFFF, true);
        int barX = x + 52;
        int barY = y + 1;
        context.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, 0xAA222222);
        int filled = Math.max(0, Math.min(BAR_WIDTH, Math.round((value / 100.0F) * BAR_WIDTH)));
        if (filled > 0) {
            context.fill(barX, barY, barX + filled, barY + BAR_HEIGHT, color);
        }
    }
}
