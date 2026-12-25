package com.shiplico.model;

/** What stops an order. The code never changes. The texts follow the locale of the client. */
public record Problem(String code, String field, String expected, String action, boolean blocking) {}
