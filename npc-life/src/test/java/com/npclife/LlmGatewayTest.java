package com.npclife;

import com.npclife.config.LlmConfig;
import com.npclife.llm.LlmException;
import com.npclife.llm.LlmGateway;
import com.npclife.llm.LlmRateLimiter;
import com.npclife.llm.LlmRequest;
import com.npclife.llm.LlmResponse;
import com.npclife.llm.LlmResponseCache;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LlmGatewayTest {
    @Test
    void returnsFallbackWhenDisabled() throws Exception {
        LlmConfig config = new LlmConfig();
        config.setEnabled(false);

        try (LlmGateway gateway = new LlmGateway(config, (c, r) -> "should not be called")) {
            LlmRequest req = new LlmRequest("kwame", "sys", "Привет", List.of(), "greet");
            LlmResponse res = gateway.requestReplyAsync(req, () -> "Кваме кивает.").get();

            assertFalse(res.fromLlm());
            assertEquals("Кваме кивает.", res.text());
            assertEquals("llm_disabled", res.fallbackReason());
        }
    }

    @Test
    void cachesRepliesAndRetries429() throws Exception {
        LlmConfig config = new LlmConfig();
        config.setEnabled(true);
        config.setProvider("groq");
        config.setApiKey("test-key-not-real");

        AtomicInteger calls = new AtomicInteger(0);
        try (LlmGateway gateway = new LlmGateway(
                config,
                (c, r) -> {
                    if (calls.incrementAndGet() == 1) {
                        throw new LlmException("Too many requests", 429, true, 1);
                    }
                    return "Живой ответ из Groq";
                },
                new LlmRateLimiter(20, 1),
                new LlmResponseCache(60, 32)
        )) {
            LlmRequest req = new LlmRequest("elizabeth", "sys", "Как дела?", List.of(), "smalltalk");
            LlmResponse first = gateway.requestReplyAsync(req, () -> "fallback").get();
            assertTrue(first.fromLlm());
            assertFalse(first.fromCache());
            assertEquals("Живой ответ из Groq", first.text());
            assertEquals(2, calls.get());

            LlmResponse second = gateway.requestReplyAsync(req, () -> "fallback").get();
            assertTrue(second.fromLlm());
            assertTrue(second.fromCache());
            assertEquals(2, calls.get());
        }
    }
}
