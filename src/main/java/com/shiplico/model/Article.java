package com.shiplico.model;

import org.jspecify.annotations.Nullable;

/** An article of a parcel that needs a customs declaration. */
public record Article(
        String name,
        @Nullable Integer quantity,
        @Nullable Integer unitPrice,
        @Nullable String reference,
        @Nullable Integer weight,
        @Nullable String hsCode,
        @Nullable String origin) {
    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static final class Builder {
        private final String name;
        private @Nullable Integer quantity;
        private @Nullable Integer unitPrice;
        private @Nullable String reference;
        private @Nullable Integer weight;
        private @Nullable String hsCode;
        private @Nullable String origin;

        private Builder(String name) {
            this.name = name;
        }

        /** 1 when it is missing. */
        public Builder quantity(int quantity) {
            this.quantity = quantity;

            return this;
        }

        /** The price of one unit without the taxes, in cents. */
        public Builder unitPrice(int unitPrice) {
            this.unitPrice = unitPrice;

            return this;
        }

        /** The reference of the product in the shop. */
        public Builder reference(String reference) {
            this.reference = reference;

            return this;
        }

        /** The weight of one unit, in grams. */
        public Builder weight(int weight) {
            this.weight = weight;

            return this;
        }

        /** The code of the product in the customs tariff: 6, 8 or 10 digits. */
        public Builder hsCode(String hsCode) {
            this.hsCode = hsCode;

            return this;
        }

        /** The country where the product was made. Two letters, such as "FR". */
        public Builder origin(String origin) {
            this.origin = origin;

            return this;
        }

        public Article build() {
            return new Article(name, quantity, unitPrice, reference, weight, hsCode, origin);
        }
    }
}
