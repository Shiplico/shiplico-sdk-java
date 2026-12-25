package com.shiplico.exception;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The order cannot change any more, or the shop has too many webhook addresses. */
public final class ConflictException extends ApiException {
    private static final long serialVersionUID = 1L;

    ConflictException(String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        super(message, status, violations, retryAfter);
    }
}
