package com.npclife.llm;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Sliding-window global rate limiter + per-NPC cooldown guard.
 * Ensures NPCs cannot spam cloud APIs on every game tick.
 */
public final class LlmRateLimiter {
    private final int maxRequestsPerMinute;
    private final long perNpcCooldownMillis;
    private final Clock clock;
    private final Deque<Long> globalTimestamps = new ArrayDeque<>();
    private final Map<String, Long> npcLastRequest = new HashMap<>();

    public LlmRateLimiter(int maxRequestsPerMinute, int perNpcCooldownSeconds) {
        this(maxRequestsPerMinute, perNpcCooldownSeconds, Clock.systemUTC());
    }

    public LlmRateLimiter(int maxRequestsPerMinute, int perNpcCooldownSeconds, Clock clock) {
        this.maxRequestsPerMinute = Math.max(1, maxRequestsPerMinute);
        this.perNpcCooldownMillis = Math.max(1, perNpcCooldownSeconds) * 1000L;
        this.clock = clock;
    }

    public synchronized boolean tryAcquire(String npcId) {
        long now = clock.millis();
        evictExpiredGlobal(now);

        if (globalTimestamps.size() >= maxRequestsPerMinute) {
            return false;
        }

        Long lastNpcCall = npcLastRequest.get(npcId);
        if (lastNpcCall != null && (now - lastNpcCall) < perNpcCooldownMillis) {
            return false;
        }

        globalTimestamps.addLast(now);
        npcLastRequest.put(npcId, now);
        return true;
    }

    private void evictExpiredGlobal(long now) {
        long cutoff = now - 60_000L;
        while (!globalTimestamps.isEmpty() && globalTimestamps.peekFirst() < cutoff) {
            globalTimestamps.removeFirst();
        }
    }
}
