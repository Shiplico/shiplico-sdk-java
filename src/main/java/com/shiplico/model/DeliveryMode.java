package com.shiplico.model;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * A way to deliver that the merchant offers at the checkout.
 *
 * @param name the {@code deliveryMode} of the order
 * @param description the delay, or another text for the buyer
 * @param carrierName the name of the carrier to show to the buyer
 * @param freeFrom the delivery is free from this amount of goods, in cents
 */
public record DeliveryMode(
        String id,
        String name,
        @Nullable String description,
        String carrier,
        String carrierName,
        String service,
        String currency,
        @Nullable Integer freeFrom,
        List<Price> prices) {
    private static final Map<String, String> TERRITORIES = Map.ofEntries(
            Map.entry("97133", "BL"),
            Map.entry("97150", "MF"),
            Map.entry("971", "GP"),
            Map.entry("972", "MQ"),
            Map.entry("973", "GF"),
            Map.entry("974", "RE"),
            Map.entry("975", "PM"),
            Map.entry("976", "YT"),
            Map.entry("986", "WF"),
            Map.entry("987", "PF"),
            Map.entry("988", "NC"));

    /**
     * What the buyer pays in a country, up to a weight.
     *
     * @param maxWeight in grams
     * @param amount in cents
     */
    public record Price(String country, int maxWeight, int amount) {}

    /**
     * Gives what the buyer pays, in cents.
     *
     * @param country two letters, such as "FR"
     * @param postalCode tells the French overseas territories apart when the country is France
     * @param weight in grams
     * @param goods the amount of the goods, in cents
     * @return null when the mode does not go to this country, or when the cart is too heavy
     */
    public @Nullable Integer priceFor(String country, @Nullable String postalCode, int weight, int goods) {
        String destination = territory(country.toUpperCase(Locale.ROOT), postalCode == null ? "" : postalCode);

        return prices.stream()
                .filter(price -> price.country().equals(destination) && weight <= price.maxWeight())
                .min(Comparator.comparingInt(Price::maxWeight))
                .map(price -> freeFrom != null && goods >= freeFrom ? 0 : price.amount())
                .orElse(null);
    }

    /** A buyer can choose the country France for an overseas territory, which has its own prices. */
    private static String territory(String country, String postalCode) {
        if (!country.equals("FR")) {
            return country;
        }
        String code = postalCode.replace(" ", "");
        String start = code.substring(0, Math.min(3, code.length()));

        return TERRITORIES.getOrDefault(code, TERRITORIES.getOrDefault(start, country));
    }
}
