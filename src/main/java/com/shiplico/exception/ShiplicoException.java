package com.shiplico.exception;

import org.jspecify.annotations.Nullable;

/** Every error of this library. */
public class ShiplicoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ShiplicoException(String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
