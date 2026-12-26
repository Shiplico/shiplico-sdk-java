package com.shiplico.model;

import org.jspecify.annotations.Nullable;

/**
 * A pickup point near the buyer.
 *
 * @param id the {@code pickupPoint} of the order
 * @param network the {@code pickupNetwork} of the order
 * @param latitude some carriers do not give the position
 * @param longitude some carriers do not give the position
 */
public record PickupPoint(
        String id,
        String network,
        String name,
        String address,
        String postalCode,
        String city,
        @Nullable Double latitude,
        @Nullable Double longitude) {}
