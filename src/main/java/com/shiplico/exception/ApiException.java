package com.shiplico.exception;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The API refused the call. */
public class ApiException extends ShiplicoException {
    private static final long serialVersionUID = 1L;

    private final int status;
    private final Violation[] violations;
    private final @Nullable Integer retryAfter;

    protected ApiException(String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        super(message, null);
        this.status = status;
        this.violations = violations.toArray(Violation[]::new);
        this.retryAfter = retryAfter;
    }

    /** Gives the class that matches the status. */
    public static ApiException of(
            String message, int status, List<Violation> violations, @Nullable Integer retryAfter) {
        return switch (status) {
            case 400, 406, 415, 422 -> new InvalidRequestException(message, status, violations, retryAfter);
            case 401 -> new AuthenticationException(message, status, violations, retryAfter);
            case 403 -> new PermissionException(message, status, violations, retryAfter);
            case 404 -> new NotFoundException(message, status, violations, retryAfter);
            case 409 -> new ConflictException(message, status, violations, retryAfter);
            case 429 -> new RateLimitException(message, status, violations, retryAfter);
            default -> new ApiException(message, status, violations, retryAfter);
        };
    }

    public int status() {
        return status;
    }

    /** The fields to correct. */
    public List<Violation> violations() {
        return List.of(violations);
    }

    /** The seconds to wait before the next call, or null when the API gives none. */
    public @Nullable Integer retryAfter() {
        return retryAfter;
    }
}
