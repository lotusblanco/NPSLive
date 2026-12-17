package com.npclife.client;

import com.npclife.NpcLifeMod;
import com.npclife.core.Profession;
import com.npclife.economy.RecipePoolRegistry;
import com.npclife.entity.NpcEntity;
import com.npclife.social.interaction.OpenNpcInventoryPayload;
import com.npclife.social.interaction.OrderCatalog;
import com.npclife.social.interaction.SocialAction;
import com.npclife.social.interaction.SocialActionRequestPayload;
import com.npclife.social.interaction.SocialCategory;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Двухуровневое социальное меню (Shift + ПКМ по NPC или игроку):
 * 4 вкладки категорий -> список действий. «Заказать деталь/предмет» открывает список заказа.
 * Все действия — заглушки: запрос уходит на сервер, а в ответ приходит окно 1/2 или результат.
 */
public class SocialMenuScreen extends Screen {
    private static final int PANEL_W = 304;
    private static final int PANEL_H = 218;
    private static final int TAB_W = 72;
    private static final int ROW_H = 22;
    private static final int ORDER_PAGE_SIZE = 5;

    private final Entity target;
    private final boolean npcTarget;
    private final String targetName;
    private SocialCategory selected;
    private boolean orderView;
    private int orderPage;
    private List<OrderCatalog.Option> orderOptions = List.of();

    public SocialMenuScreen(Entity target) {
        super(Text.literal("Взаимодействие"));
        this.target = target;
        this.npcTarget = target instanceof NpcEntity;
        this.targetName = target.getName().getString();
    }

    private int left() {
        return (this.width - PANEL_W) / 2;
    }

    private int top() {
        return Math.max(4, (this.height - PANEL_H) / 2);
    }

    @Override
    protected void init() {
        this.clearChildren();
        int left = left();
        int top = top();
        int contentY = top + 52;

        if (this.orderView) {
            initOrderView(left, top, contentY);
        } else {
            // вкладки категорий
            int x = left + 8;
            for (SocialCategory category : SocialCategory.values()) {
                ButtonWidget tab = ButtonWidget.builder(Text.literal(category.labelRu()), btn -> {
                    this.selected = category;
                    this.init();
                }).dimensions(x, top + 24, TAB_W, 20).build();
                tab.active = category != this.selected;
                this.addDrawableChild(tab);
                x += TAB_W + 4;
            }
            // действия выбранной категории
            if (this.selected != null) {
                int y = contentY;
                for (SocialAction action : SocialAction.inCategory(this.selected)) {
                    this.addDrawableChild(ButtonWidget.builder(Text.literal(action.labelRu()), btn -> onActionClicked(action))
                            .dimensions(left + 8, y, PANEL_W - 16, 20).build());
                    y += ROW_H;
                }
            }
        }

        // нижний ряд: инвентарь (только NPC) + закрыть
        int footerY = top + PANEL_H - 28;
        if (this.npcTarget) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Открыть инвентарь"), btn -> {
                ClientPlayNetworking.send(new OpenNpcInventoryPayload(this.target.getId()));
                this.close();
            }).dimensions(left + 8, footerY, 140, 20).build());
        }
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), btn -> this.close())
                .dimensions(left + PANEL_W - 8 - 140, footerY, 140, 20).build());
    }

    private void initOrderView(int left, int top, int contentY) {
        int total = this.orderOptions.size();
        int pages = Math.max(1, (total + ORDER_PAGE_SIZE - 1) / ORDER_PAGE_SIZE);
        this.orderPage = Math.max(0, Math.min(this.orderPage, pages - 1));
        int from = this.orderPage * ORDER_PAGE_SIZE;
        int to = Math.min(total, from + ORDER_PAGE_SIZE);

        int y = contentY - 8;
        for (int i = from; i < to; i++) {
            OrderCatalog.Option option = this.orderOptions.get(i);
            this.addDrawableChild(ButtonWidget.builder(Text.literal(option.label()), btn -> sendRequest(SocialAction.ORDER_ITEM, option.id()))
                    .dimensions(left + 8, y, PANEL_W - 16, 20).build());
            y += ROW_H;
        }

        int navY = contentY - 8 + ORDER_PAGE_SIZE * ROW_H + 4;
        ButtonWidget prev = ButtonWidget.builder(Text.literal("◀"), btn -> {
            this.orderPage--;
            this.init();
        }).dimensions(left + 8, navY, 30, 20).build();
        prev.active = this.orderPage > 0;
        this.addDrawableChild(prev);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), btn -> {
            this.orderView = false;
            this.init();
        }).dimensions(left + PANEL_W / 2 - 40, navY, 80, 20).build());

        ButtonWidget next = ButtonWidget.builder(Text.literal("▶"), btn -> {
            this.orderPage++;
            this.init();
        }).dimensions(left + PANEL_W - 8 - 30, navY, 30, 20).build();
        next.active = this.orderPage < pages - 1;
        this.addDrawableChild(next);
    }

    private void onActionClicked(SocialAction action) {
        if (action.requiresDetail()) {
            Profession profession = this.target instanceof NpcEntity npc ? npc.getProfession() : null;
            RecipePoolRegistry registry = NpcLifeMod.getRecipePoolRegistry() != null
                    ? NpcLifeMod.getRecipePoolRegistry()
                    : RecipePoolRegistry.createDefaultCanonical();
            this.orderOptions = OrderCatalog.optionsFor(profession, registry);
            this.orderPage = 0;
            this.orderView = true;
            this.init();
        } else {
            sendRequest(action, "");
        }
    }

    private void sendRequest(SocialAction action, String detail) {
        ClientPlayNetworking.send(new SocialActionRequestPayload(this.target.getId(), action.id(), detail));
        this.close();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        int left = left();
        int top = top();
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xCC101018);
        context.fill(left, top, left + PANEL_W, top + 1, 0xFFFFD54F);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int left = left();
        int top = top();
        String header = this.targetName;
        if (this.target instanceof NpcEntity npc) {
            header += " — " + npc.getProfession().displayNameRu();
        }
        context.drawText(this.textRenderer, header, left + 8, top + 8, 0xFFFFD54F, true);

        if (this.orderView) {
            String sub = this.npcTarget ? "Заказ: что умеет делать этот мастер" : "Заказ: базовый список добычи";
            context.drawText(this.textRenderer, sub, left + 8, top + 26, 0xFFE0E0E0, false);
            if (this.orderOptions.isEmpty()) {
                context.drawCenteredTextWithShadow(this.textRenderer, "Этот персонаж ничего не производит",
                        left + PANEL_W / 2, top + 80, 0xFFEF9A9A);
            } else {
                int pages = Math.max(1, (this.orderOptions.size() + ORDER_PAGE_SIZE - 1) / ORDER_PAGE_SIZE);
                context.drawCenteredTextWithShadow(this.textRenderer, (this.orderPage + 1) + "/" + pages,
                        left + PANEL_W / 2 + 60, top + 186 - 20, 0xFF9E9E9E);
            }
        } else if (this.selected == null) {
            context.drawCenteredTextWithShadow(this.textRenderer, "Выберите категорию",
                    left + PANEL_W / 2, top + 100, 0xFF9E9E9E);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
