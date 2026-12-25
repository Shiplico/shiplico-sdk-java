package com.shiplico.model;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * An order of the shop. The API never returns the address of the buyer.
 *
 * @param id the identifier of the order in the shop
 * @param status pending, ready, blocked, processing, labelled or excluded
 * @param parcels the references of the parcels
 */
public record Order(
        String id,
        String reference,
        String status,
        List<Problem> problems,
        List<String> parcels,
        OffsetDateTime placedAt,
        OffsetDateTime importedAt) {
    public Order {
        parcels = parcels.stream().map(ResourcePath::identifier).toList();
    }
}
