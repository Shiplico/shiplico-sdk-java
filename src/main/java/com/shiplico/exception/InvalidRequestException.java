package com.shiplico.exception;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** A field is unknown, too long or badly written. See the violations. */
public final class InvalidRequestException extends ApiException {
    private static final long serialVersionUID = 1L;

    InvalidRequestException(String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        super(message, status, violations, retryAfter);
    }
}
