package com.shiplico.model;

import java.time.OffsetDateTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** An order as the shop knows it. */
public record OrderParams(
        String reference,
        @Nullable String deliveryMode,
        @Nullable String weight,
        @Nullable String weightUnit,
        @Nullable String pickupPoint,
        @Nullable String pickupNetwork,
        @Nullable String trackingNumber,
        @Nullable OffsetDateTime placedAt,
        @Nullable Recipient recipient,
        @Nullable List<Article> articles,
        @Nullable String currency,
        @Nullable Integer shippingPrice) {
    /** @param reference the reference that you see in your shop */
    public static Builder builder(String reference) {
        return new Builder(reference);
    }

    public static final class Builder {
        private final String reference;
        private @Nullable String deliveryMode;
        private @Nullable String weight;
        private @Nullable String weightUnit;
        private @Nullable String pickupPoint;
        private @Nullable String pickupNetwork;
        private @Nullable String trackingNumber;
        private @Nullable OffsetDateTime placedAt;
        private @Nullable Recipient recipient;
        private @Nullable List<Article> articles;
        private @Nullable String currency;
        private @Nullable Integer shippingPrice;

        private Builder(String reference) {
            this.reference = reference;
        }

        /** The delivery mode as the shop names it. A delivery rule links it to a service. */
        public Builder deliveryMode(String deliveryMode) {
            this.deliveryMode = deliveryMode;

            return this;
        }

        /** A decimal number, such as "1.6". */
        public Builder weight(String weight) {
            this.weight = weight;

            return this;
        }

        /** kg, g, lb or oz. The unit of the shop when it is missing. */
        public Builder weightUnit(String weightUnit) {
            this.weightUnit = weightUnit;

            return this;
        }

        public Builder pickupPoint(String pickupPoint) {
            this.pickupPoint = pickupPoint;

            return this;
        }

        /** colissimo, mondial_relay, gls, dpd or chronopost. */
        public Builder pickupNetwork(String pickupNetwork) {
            this.pickupNetwork = pickupNetwork;

            return this;
        }

        /** Only if the order has shipped already. */
        public Builder trackingNumber(String trackingNumber) {
            this.trackingNumber = trackingNumber;

            return this;
        }

        public Builder placedAt(OffsetDateTime placedAt) {
            this.placedAt = placedAt;

            return this;
        }

        public Builder recipient(Recipient recipient) {
            this.recipient = recipient;

            return this;
        }

        /** Shiplico keeps them only for a parcel that needs a customs declaration. */
        public Builder articles(List<Article> articles) {
            this.articles = List.copyOf(articles);

            return this;
        }

        /** The currency of the prices, such as "EUR". */
        public Builder currency(String currency) {
            this.currency = currency;

            return this;
        }

        /** What the buyer pays for the delivery without the taxes, in cents. */
        public Builder shippingPrice(int shippingPrice) {
            this.shippingPrice = shippingPrice;

            return this;
        }

        public OrderParams build() {
            return new OrderParams(
                    reference,
                    deliveryMode,
                    weight,
                    weightUnit,
                    pickupPoint,
                    pickupNetwork,
                    trackingNumber,
                    placedAt,
                    recipient,
                    articles,
                    currency,
                    shippingPrice);
        }
    }
}
