package com.shiplico.exception;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The shop made too many calls. Wait for the number of seconds given by retryAfter(). */
public final class RateLimitException extends ApiException {
    private static final long serialVersionUID = 1L;

    RateLimitException(String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        super(message, status, violations, retryAfter);
    }
}
