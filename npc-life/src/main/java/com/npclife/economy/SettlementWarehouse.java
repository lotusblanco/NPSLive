package com.npclife.economy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Atomic material ledger for settlement storage (WH-001..009).
 * Prevents two NPCs from claiming the same unreserved resources concurrently.
 */
public final class SettlementWarehouse {
    private final Map<String, Integer> totalStock = new HashMap<>();
    private final Map<UUID, Map<String, Integer>> reservationsByOrder = new HashMap<>();
    private final Map<String, Integer> reservedTotals = new HashMap<>();

    public synchronized void deposit(String itemId, int amount) {
        if (amount <= 0) return;
        totalStock.merge(itemId, amount, Integer::sum);
    }

    public synchronized int getTotal(String itemId) {
        return totalStock.getOrDefault(itemId, 0);
    }

    public synchronized int getReserved(String itemId) {
        return reservedTotals.getOrDefault(itemId, 0);
    }

    public synchronized int getAvailable(String itemId) {
        return Math.max(0, getTotal(itemId) - getReserved(itemId));
    }

    public synchronized boolean reserveForOrder(UUID orderId, Map<String, Integer> required) {
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            if (getAvailable(entry.getKey()) < entry.getValue()) {
                return false;
            }
        }
        Map<String, Integer> orderMap = reservationsByOrder.computeIfAbsent(orderId, id -> new HashMap<>());
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            orderMap.merge(entry.getKey(), entry.getValue(), Integer::sum);
            reservedTotals.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
        return true;
    }

    public synchronized void releaseReservation(UUID orderId) {
        Map<String, Integer> orderMap = reservationsByOrder.remove(orderId);
        if (orderMap == null) return;
        for (Map.Entry<String, Integer> entry : orderMap.entrySet()) {
            reservedTotals.computeIfPresent(entry.getKey(), (k, cur) -> {
                int next = cur - entry.getValue();
                return next > 0 ? next : null;
            });
        }
    }

    public synchronized boolean consumeReserved(UUID orderId) {
        Map<String, Integer> orderMap = reservationsByOrder.remove(orderId);
        if (orderMap == null) return false;
        for (Map.Entry<String, Integer> entry : orderMap.entrySet()) {
            String itemId = entry.getKey();
            int qty = entry.getValue();
            reservedTotals.computeIfPresent(itemId, (k, cur) -> (cur - qty) > 0 ? (cur - qty) : null);
            totalStock.computeIfPresent(itemId, (k, cur) -> (cur - qty) > 0 ? (cur - qty) : null);
        }
        return true;
    }
}
