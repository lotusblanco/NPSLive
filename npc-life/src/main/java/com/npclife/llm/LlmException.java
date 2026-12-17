package com.npclife.llm;

/**
 * Typed exception for HTTP/API/rate-limit/timeout failures in OpenAI-compatible clients.
 */
public final class LlmException extends RuntimeException {
    private final int statusCode;
    private final boolean retryable;
    private final long retryAfterSeconds;

    public LlmException(String message, int statusCode, boolean retryable, long retryAfterSeconds) {
        super(message);
        this.statusCode = statusCode;
        this.retryable = retryable;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public LlmException(String message, Throwable cause, boolean retryable) {
        super(message, cause);
        this.statusCode = -1;
        this.retryable = retryable;
        this.retryAfterSeconds = 0L;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isRetryable() {
        return retryable;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
