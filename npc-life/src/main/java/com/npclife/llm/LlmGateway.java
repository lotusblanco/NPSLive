package com.npclife.llm;

import com.npclife.config.LlmConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * Asynchronous orchestrator for NPC dialogue generation.
 * Enforces bounded queue, rate limits, response cache, retries/429 backoff,
 * circuit breaker, and graceful offline fallback when LLM is disabled or down.
 */
public final class LlmGateway implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger("npclife-llm");

    @FunctionalInterface
    public interface Transport {
        String complete(LlmConfig config, LlmRequest request);
    }

    private final LlmConfig config;
    private final Transport transport;
    private final LlmRateLimiter rateLimiter;
    private final LlmResponseCache cache;
    private final ExecutorService executor;

    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicLong circuitOpenUntilMillis = new AtomicLong(0L);

    public LlmGateway(LlmConfig config) {
        this(config, new OpenAiCompatibleClient(config.getRequestTimeoutSeconds())::completeChat);
    }

    public LlmGateway(LlmConfig config, Transport transport) {
        this(
                config,
                transport,
                new LlmRateLimiter(config.getMaxRequestsPerMinute(), config.getPerNpcCooldownSeconds()),
                new LlmResponseCache(config.getCacheTtlSeconds(), config.getCacheMaxEntries())
        );
    }

    public LlmGateway(LlmConfig config, Transport transport, LlmRateLimiter rateLimiter, LlmResponseCache cache) {
        this.config = config;
        this.transport = transport;
        this.rateLimiter = rateLimiter;
        this.cache = cache;
        this.executor = new ThreadPoolExecutor(
                1,
                2,
                30L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(config.getMaxQueueSize()),
                r -> {
                    Thread t = new Thread(r, "npclife-llm-worker");
                    t.setDaemon(true);
                    return t;
                }
        );
    }

    public CompletableFuture<LlmResponse> requestReplyAsync(LlmRequest request, Supplier<String> fallbackSupplier) {
        if (!config.isEnabled()) {
            return CompletableFuture.completedFuture(LlmResponse.fallback(fallbackSupplier.get(), "llm_disabled"));
        }
        if (!config.hasUsableApiKey()) {
            return CompletableFuture.completedFuture(LlmResponse.fallback(fallbackSupplier.get(), "missing_api_key"));
        }
        if (System.currentTimeMillis() < circuitOpenUntilMillis.get()) {
            return CompletableFuture.completedFuture(LlmResponse.fallback(fallbackSupplier.get(), "circuit_open"));
        }

        String cacheKey = buildCacheKey(request);
        Optional<String> cached = cache.getIfValid(cacheKey);
        if (cached.isPresent()) {
            return CompletableFuture.completedFuture(
                    LlmResponse.cached(cached.get(), config.getProvider(), config.getEffectiveModel())
            );
        }

        if (!rateLimiter.tryAcquire(request.npcId())) {
            return CompletableFuture.completedFuture(LlmResponse.fallback(fallbackSupplier.get(), "rate_limited_local"));
        }

        try {
            return CompletableFuture.supplyAsync(() -> executeWithRetries(request, cacheKey, fallbackSupplier), executor);
        } catch (RejectedExecutionException queueFull) {
            return CompletableFuture.completedFuture(LlmResponse.fallback(fallbackSupplier.get(), "queue_full"));
        }
    }

    private LlmResponse executeWithRetries(LlmRequest request, String cacheKey, Supplier<String> fallbackSupplier) {
        int maxAttempts = config.getMaxRetries() + 1;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                String text = transport.complete(config, request);
                consecutiveFailures.set(0);
                cache.put(cacheKey, text);
                return LlmResponse.live(text, config.getProvider(), config.getEffectiveModel());
            } catch (LlmException ex) {
                LOGGER.warn("LLM attempt {}/{} failed for {}: {}", attempt, maxAttempts, request.npcId(), ex.getMessage());
                if (!ex.isRetryable() || attempt == maxAttempts) {
                    recordFailureAndMaybeOpenCircuit();
                    return LlmResponse.fallback(fallbackSupplier.get(), "api_error_" + ex.getStatusCode());
                }
                sleepBackoff(attempt, ex.getRetryAfterSeconds());
            } catch (Exception ex) {
                LOGGER.warn("Unexpected LLM failure on attempt {}/{} for {}: {}", attempt, maxAttempts, request.npcId(), ex.getMessage());
                if (attempt == maxAttempts) {
                    recordFailureAndMaybeOpenCircuit();
                    return LlmResponse.fallback(fallbackSupplier.get(), "unexpected_error");
                }
                sleepBackoff(attempt, 0L);
            }
        }
        return LlmResponse.fallback(fallbackSupplier.get(), "exhausted_retries");
    }

    private void recordFailureAndMaybeOpenCircuit() {
        if (consecutiveFailures.incrementAndGet() >= 5) {
            circuitOpenUntilMillis.set(System.currentTimeMillis() + 60_000L);
            LOGGER.warn("LLM circuit breaker opened for 60s due to repeated provider failures.");
        }
    }

    private static void sleepBackoff(int attempt, long retryAfterSeconds) {
        long backoffMs = retryAfterSeconds > 0
                ? retryAfterSeconds * 1000L
                : Math.min(10_000L, 500L * (1L << (attempt - 1)));
        try {
            Thread.sleep(backoffMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String buildCacheKey(LlmRequest request) {
        String raw = config.getProvider() + "|" + config.getEffectiveModel() + "|" +
                request.npcId() + "|" + request.cacheKeyHint() + "|" + request.userPrompt();
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            return raw;
        }
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}
