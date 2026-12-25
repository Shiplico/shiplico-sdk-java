package com.shiplico.exception;

import java.io.Serializable;

/** A field that the API refuses. */
public record Violation(String propertyPath, String message) implements Serializable {}
