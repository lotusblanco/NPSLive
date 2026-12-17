package com.npclife.economy;

/**
 * Eight-stage lifecycle for inter-profession ProductionOrders (Stage 4C / Э4В_3).
 */
public enum ProductionOrderStatus {
    CREATED,
    VALIDATED,
    CHECKING_STOCK,
    WAITING_RESOURCES,
    RESERVED,
    SCHEDULED,
    IN_PROGRESS,
    READY_FOR_DELIVERY,
    COMPLETED,
    CANCELLED,
    REJECTED
}
