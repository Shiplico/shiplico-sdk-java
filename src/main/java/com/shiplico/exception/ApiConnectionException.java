package com.shiplico.exception;

import org.jspecify.annotations.Nullable;

/** The API did not answer. For a call that writes, the API may have done the work. */
public final class ApiConnectionException extends ShiplicoException {
    private static final long serialVersionUID = 1L;

    public ApiConnectionException(String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
