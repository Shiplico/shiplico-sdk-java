package com.shiplico.model;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * A parcel and its tracking number.
 *
 * @param order the identifier of the order in the shop
 * @param status draft, requested, labelled, refused, uncertain or cancelled
 * @param carrierName the name to show to the buyer
 * @param weight in grams
 * @param trackingUrl the page of the carrier
 * @param trackingPage the page of the shop for the buyer, when the shop has one
 * @param isReturn the buyer sends this parcel back to the shop
 * @param simulated the label is a specimen: do not send its number to the buyer
 */
public record Parcel(
        String reference,
        String order,
        String status,
        String carrier,
        String carrierName,
        String service,
        int weight,
        @Nullable String trackingNumber,
        @Nullable String trackingUrl,
        @Nullable String trackingPage,
        boolean isReturn,
        boolean simulated,
        @Nullable OffsetDateTime labelledAt) {
    public Parcel {
        order = ResourcePath.identifier(order);
    }
}
