package com.npclife.llm;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Thread-safe bounded LRU + TTL cache for LLM replies.
 */
public final class LlmResponseCache {
    private record Entry(String text, long expiresAtMillis) {
    }

    private final long ttlMillis;
    private final Clock clock;
    private final LinkedHashMap<String, Entry> cache;

    public LlmResponseCache(int ttlSeconds, int maxEntries) {
        this(ttlSeconds, maxEntries, Clock.systemUTC());
    }

    public LlmResponseCache(int ttlSeconds, int maxEntries, Clock clock) {
        this.ttlMillis = Math.max(0, ttlSeconds) * 1000L;
        this.clock = clock;
        int limit = Math.max(1, maxEntries);
        this.cache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Entry> eldest) {
                return size() > limit;
            }
        };
    }

    public synchronized Optional<String> getIfValid(String key) {
        if (ttlMillis == 0 || key == null || key.isBlank()) {
            return Optional.empty();
        }
        Entry entry = cache.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (clock.millis() > entry.expiresAtMillis()) {
            cache.remove(key);
            return Optional.empty();
        }
        return Optional.of(entry.text());
    }

    public synchronized void put(String key, String text) {
        if (ttlMillis == 0 || key == null || key.isBlank() || text == null) {
            return;
        }
        cache.put(key, new Entry(text, clock.millis() + ttlMillis));
    }
}
