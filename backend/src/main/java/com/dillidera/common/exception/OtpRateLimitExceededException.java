package com.dillidera.common.exception;

public class OtpRateLimitExceededException extends RuntimeException {

    private final long retryAfterSeconds;

    public OtpRateLimitExceededException(
            String message,
            long retryAfterSeconds
    ) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}