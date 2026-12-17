package com.npclife.client.screen;

import com.npclife.screen.WardrobeScreenHandler;
import com.npclife.wardrobe.WardrobeInventory;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class WardrobeScreen extends HandledScreen<WardrobeScreenHandler> {
    public WardrobeScreen(WardrobeScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 190;
        this.playerInventoryTitleY = 96;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = this.x;
        int y = this.y;

        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFFC6C6C6);
        context.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF373737);

        context.fill(x + 54, y + 16, x + 142, y + 92, 0xFF1E1E1E);
        context.drawBorder(x + 53, y + 15, 90, 78, 0xFF555555);

        for (Slot slot : this.handler.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            int bgColor = slot.id < WardrobeInventory.TOTAL_SLOTS ? 0xFF7A7A8C : 0xFF8B8B8B;
            context.fill(sx, sy, sx + 18, sy + 18, bgColor);
            context.drawBorder(sx, sy, 18, 18, 0xFF373737);
        }

        LivingEntity previewEntity = resolvePreviewEntity();
        if (previewEntity != null) {
            InventoryScreen.drawEntity(
                    context,
                    x + 54, y + 16, x + 142, y + 92,
                    30, 0.0625f,
                    mouseX, mouseY,
                    previewEntity
            );
        }
    }

    private LivingEntity resolvePreviewEntity() {
        if (this.client == null || this.client.world == null) return null;
        int targetId = this.handler.getTargetEntityId();
        if (targetId < 0) {
            return this.client.player;
        }
        Entity entity = this.client.world.getEntityById(targetId);
        return entity instanceof LivingEntity living ? living : null;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        if (this.focusedSlot != null && !this.focusedSlot.hasStack() && this.focusedSlot.id < WardrobeInventory.TOTAL_SLOTS) {
            context.drawTooltip(this.textRenderer, WardrobeScreenHandler.getSlotTooltipName(this.focusedSlot.id), mouseX, mouseY);
        } else {
            this.drawMouseoverTooltip(context, mouseX, mouseY);
        }
    }
}
