package com.npclife.client;

import com.npclife.social.interaction.SocialAction;
import com.npclife.social.interaction.SocialResponsePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

/**
 * Окно целевого игрока: «Игрок X: <действие>» с кнопками 1. Согласиться / 2. Отказать.
 * Клавиши 1 и 2 работают как быстрые ответы; Esc считается отказом.
 */
public class SocialPromptScreen extends Screen {
    private static final int W = 240;
    private static final int H = 84;

    private final UUID requestId;
    private final String initiator;
    private final String actionLine;
    private boolean answered;

    public SocialPromptScreen(UUID requestId, String initiator, SocialAction action, String detailLabel) {
        super(Text.literal("Запрос"));
        this.requestId = requestId;
        this.initiator = initiator;
        this.actionLine = detailLabel == null || detailLabel.isEmpty()
                ? action.labelRu() : action.labelRu() + ": " + detailLabel;
    }

    @Override
    protected void init() {
        int left = (this.width - W) / 2;
        int top = (this.height - H) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("1. Согласиться"), b -> answer(true))
                .dimensions(left + 10, top + H - 30, 106, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("2. Отказать"), b -> answer(false))
                .dimensions(left + W - 116, top + H - 30, 106, 20).build());
    }

    private void answer(boolean accept) {
        if (this.answered) {
            return;
        }
        this.answered = true;
        ClientPlayNetworking.send(new SocialResponsePayload(this.requestId, accept));
        this.close();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_1 || keyCode == GLFW.GLFW_KEY_KP_1) {
            answer(true);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_2 || keyCode == GLFW.GLFW_KEY_KP_2 || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            answer(false);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // Esc обрабатывается в keyPressed как «Отказать»
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        int left = (this.width - W) / 2;
        int top = (this.height - H) / 2;
        context.fill(left, top, left + W, top + H, 0xCC101018);
        context.fill(left, top, left + W, top + 1, 0xFFFFD54F);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = (this.height - H) / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.initiator, cx, top + 10, 0xFFFFD54F);
        context.drawCenteredTextWithShadow(this.textRenderer, this.actionLine, cx, top + 28, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
