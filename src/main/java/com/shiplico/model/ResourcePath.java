package com.shiplico.model;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** The API links its resources by their address, such as "/orders/1001". */
final class ResourcePath {
    private ResourcePath() {}

    static String identifier(String path) {
        // A plus sign is a space for this decoder only, not in a path.
        String encoded = path.substring(path.lastIndexOf('/') + 1).replace("+", "%2B");

        return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
    }
}
