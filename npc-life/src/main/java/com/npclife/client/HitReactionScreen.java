package com.npclife.client;

import com.npclife.social.interaction.HitReactionChoicePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

/**
 * Компактное окно реакции на удар: 1. Обидеться / 2. Дать сдачи.
 * Закрывается само через 10 секунд (как и запрос на сервере); Esc — игнорировать удар.
 */
public class HitReactionScreen extends Screen {
    private static final int W = 200;
    private static final int H = 56;
    private static final int TIMEOUT_TICKS = 200;

    private final UUID reactionId;
    private final String attacker;
    private int ticksLeft = TIMEOUT_TICKS;
    private boolean answered;

    public HitReactionScreen(UUID reactionId, String attacker) {
        super(Text.literal("Вас ударили"));
        this.reactionId = reactionId;
        this.attacker = attacker;
    }

    @Override
    protected void init() {
        int left = (this.width - W) / 2;
        int top = 16;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("1. Обидеться"), b -> choose(false))
                .dimensions(left + 8, top + H - 26, 88, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("2. Дать сдачи"), b -> choose(true))
                .dimensions(left + W - 96, top + H - 26, 88, 20).build());
    }

    private void choose(boolean retaliate) {
        if (this.answered) {
            return;
        }
        this.answered = true;
        ClientPlayNetworking.send(new HitReactionChoicePayload(this.reactionId, retaliate));
        this.close();
    }

    @Override
    public void tick() {
        if (--this.ticksLeft <= 0) {
            this.close();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_1 || keyCode == GLFW.GLFW_KEY_KP_1) {
            choose(false);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_2 || keyCode == GLFW.GLFW_KEY_KP_2) {
            choose(true);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // без затемнения мира: окно компактное и не должно закрывать бой
        int left = (this.width - W) / 2;
        context.fill(left, 16, left + W, 16 + H, 0xCC101018);
        context.fill(left, 16, left + W, 17, 0xFFEF5350);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.attacker + " ударил вас", this.width / 2, 16 + 8, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
