package com.npclife.economy;

import com.npclife.core.NpcCharacterId;

import java.util.Map;
import java.util.UUID;

/**
 * Formalized order between a requester NPC/player and a craftsman NPC.
 */
public final class ProductionOrder {
    private final UUID orderId;
    private final NpcCharacterId requester;
    private final NpcCharacterId producer;
    private final String recipeId;
    private final int quantity;
    private final Map<String, Integer> requiredMaterials;
    private ProductionOrderStatus status = ProductionOrderStatus.CREATED;

    public ProductionOrder(
            NpcCharacterId requester,
            NpcCharacterId producer,
            String recipeId,
            int quantity,
            Map<String, Integer> requiredMaterials
    ) {
        this.orderId = UUID.randomUUID();
        this.requester = requester;
        this.producer = producer;
        this.recipeId = recipeId;
        this.quantity = Math.max(1, quantity);
        this.requiredMaterials = Map.copyOf(requiredMaterials);
    }

    public UUID orderId() {
        return orderId;
    }

    public NpcCharacterId requester() {
        return requester;
    }

    public NpcCharacterId producer() {
        return producer;
    }

    public String recipeId() {
        return recipeId;
    }

    public int quantity() {
        return quantity;
    }

    public Map<String, Integer> requiredMaterials() {
        return requiredMaterials;
    }

    public ProductionOrderStatus status() {
        return status;
    }

    public void transitionTo(ProductionOrderStatus next) {
        this.status = next;
    }
}
