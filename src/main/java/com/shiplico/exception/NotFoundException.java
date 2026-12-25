package com.shiplico.exception;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The shop has no such order, parcel or address. */
public final class NotFoundException extends ApiException {
    private static final long serialVersionUID = 1L;

    NotFoundException(String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        super(message, status, violations, retryAfter);
    }
}
