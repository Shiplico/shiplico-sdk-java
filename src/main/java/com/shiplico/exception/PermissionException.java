package com.shiplico.exception;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The plan of the shop does not include the API. */
public final class PermissionException extends ApiException {
    private static final long serialVersionUID = 1L;

    PermissionException(String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        super(message, status, violations, retryAfter);
    }
}
