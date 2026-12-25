package com.shiplico.exception;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The key is missing, unknown or revoked. */
public final class AuthenticationException extends ApiException {
    private static final long serialVersionUID = 1L;

    AuthenticationException(String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        super(message, status, violations, retryAfter);
    }
}
