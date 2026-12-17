package com.npclife.client;

import com.npclife.NpcLifeMod;
import com.npclife.core.NpcCharacterId;
import com.npclife.social.RelationshipEntry;
import com.npclife.social.RelationshipState;
import com.npclife.social.RelationshipToggleEnemyPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Экран отношений (горячая клавиша P): слева/сверху кнопки Игрока и 9 NPC,
 * справа — отношения выбранного персонажа со всеми остальными.
 */
public class RelationshipScreen extends Screen {
    private String selectedActorId = RelationshipState.PLAYER_ACTOR_ID;
    private final List<ButtonWidget> toggleEnemyButtons = new ArrayList<>();

    public RelationshipScreen() {
        super(Text.literal("Отношения поселения"));
    }

    @Override
    protected void init() {
        this.clearChildren();
        this.toggleEnemyButtons.clear();

        int leftX = 16;
        int topY = 20;
        int btnWidth = 104;
        int btnHeight = 16;

        // Отдельная кнопка Игрок
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Игрок"), btn -> {
            this.selectedActorId = RelationshipState.PLAYER_ACTOR_ID;
            this.init();
        }).dimensions(leftX, topY, btnWidth, btnHeight).build());

        // Иконки/кнопки всех 9 NPC
        int idx = 1;
        for (NpcCharacterId id : NpcCharacterId.values()) {
            int y = topY + idx * 18;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("   " + id.displayNameRu()), btn -> {
                this.selectedActorId = id.name();
                this.init();
            }).dimensions(leftX, y, btnWidth, btnHeight).build());
            idx++;
        }

        // Кнопки переключения "Враг" (только когда выбран Игрок и шкала враждебности == 20)
        if (RelationshipState.PLAYER_ACTOR_ID.equals(this.selectedActorId)) {
            int row = 0;
            for (String targetId : RelationshipState.allActorIds()) {
                if (targetId.equals(this.selectedActorId)) {
                    continue;
                }
                RelationshipEntry entry = ClientRelationshipState.get(this.selectedActorId, targetId);
                if (entry.getEnemyScore() >= 20) {
                    int rowY = 38 + row * 20;
                    String label = entry.isEnemy() ? "Откл. Враг" : "Вкл. Враг";
                    ButtonWidget toggleBtn = ButtonWidget.builder(Text.literal(label), btn -> {
                        ClientPlayNetworking.send(new RelationshipToggleEnemyPayload(targetId));
                    }).dimensions(this.width - 96, rowY - 2, 80, 16).build();
                    this.addDrawableChild(toggleBtn);
                    this.toggleEnemyButtons.add(toggleBtn);
                }
                row++;
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawText(this.textRenderer, "Персонаж: " + displayName(this.selectedActorId),
                134, 18, 0xFFFFD54F, true);

        // Иконки голов поверх кнопок NPC
        int idx = 1;
        for (NpcCharacterId id : NpcCharacterId.values()) {
            int iconX = 20;
            int iconY = 20 + idx * 18 + 2;
            Identifier tex = Identifier.of(NpcLifeMod.MOD_ID, "textures/entity/npc/" + id.textureId() + ".png");
            context.drawTexture(tex, iconX, iconY, 12, 12, 8.0F, 8.0F, 8, 8, 64, 64);
            idx++;
        }

        // Таблица отношений выбранного персонажа ко всем остальным
        int row = 0;
        int startX = 134;
        for (String targetId : RelationshipState.allActorIds()) {
            if (targetId.equals(this.selectedActorId)) {
                continue;
            }
            int rowY = 38 + row * 20;
            RelationshipEntry e = ClientRelationshipState.get(this.selectedActorId, targetId);

            context.fill(startX - 4, rowY - 3, this.width - 14, rowY + 15, 0x55000000);
            context.drawText(this.textRenderer, displayName(targetId), startX, rowY + 2, 0xFFFFFFFF, true);

            String status = String.format(
                    "Друг: %s | Враг: %s (%d/20) | Отнош.: %s | Близкие: %s (%d/20)",
                    e.isFriend() ? "Да" : "Нет",
                    e.isEnemy() ? "Да" : "Нет", e.getEnemyScore(),
                    e.isInRelationship() ? "Да" : "Нет",
                    e.isClose() ? "Да" : "Нет", e.getCloseScore()
            );
            int color = e.isEnemy() ? 0xFFEF5350 : (e.isInRelationship() ? 0xFFF48FB1 : (e.isClose() ? 0xFF81C784 : 0xFFE0E0E0));
            context.drawText(this.textRenderer, status, startX + 74, rowY + 2, color, true);
            row++;
        }
    }

    private static String displayName(String actorId) {
        if (RelationshipState.PLAYER_ACTOR_ID.equals(actorId)) {
            return "Игрок";
        }
        try {
            return NpcCharacterId.valueOf(actorId).displayNameRu();
        } catch (IllegalArgumentException e) {
            return actorId;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
