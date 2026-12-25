package com.shiplico.exception;

/** The message does not come from Shiplico, or it is too old. */
public final class SignatureVerificationException extends ShiplicoException {
    private static final long serialVersionUID = 1L;

    public SignatureVerificationException(String message) {
        super(message, null);
    }
}
