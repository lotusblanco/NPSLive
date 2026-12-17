package com.npclife.client;

import com.npclife.social.interaction.SocialAction;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Карточка результата: как ответил NPC / игрок (Согласиться или Отказать). */
public class SocialResultScreen extends Screen {
    private static final int W = 240;
    private static final int H = 84;

    private final String responder;
    private final String actionLine;
    private final boolean accepted;
    private final boolean timedOut;

    public SocialResultScreen(String responder, SocialAction action, String detailLabel,
                              boolean accepted, boolean timedOut) {
        super(Text.literal("Ответ"));
        this.responder = responder;
        this.actionLine = detailLabel == null || detailLabel.isEmpty()
                ? action.labelRu() : action.labelRu() + ": " + detailLabel;
        this.accepted = accepted;
        this.timedOut = timedOut;
    }

    @Override
    protected void init() {
        int left = (this.width - W) / 2;
        int top = (this.height - H) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("OK"), b -> this.close())
                .dimensions(left + W / 2 - 40, top + H - 28, 80, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        int left = (this.width - W) / 2;
        int top = (this.height - H) / 2;
        context.fill(left, top, left + W, top + H, 0xCC101018);
        context.fill(left, top, left + W, top + 1, this.accepted ? 0xFF81C784 : 0xFFEF5350);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = (this.height - H) / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.responder + " отвечает:", cx, top + 8, 0xFFFFD54F);
        context.drawCenteredTextWithShadow(this.textRenderer, this.actionLine, cx, top + 22, 0xFFE0E0E0);
        String verdict = this.timedOut ? "Нет ответа — считается отказом" : (this.accepted ? "1. Согласиться" : "2. Отказать");
        context.drawCenteredTextWithShadow(this.textRenderer, verdict, cx, top + 38,
                this.accepted ? 0xFF81C784 : 0xFFEF5350);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
