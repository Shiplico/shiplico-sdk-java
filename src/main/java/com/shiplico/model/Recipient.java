package com.shiplico.model;

import org.jspecify.annotations.Nullable;

/** The address of the buyer. A wrong address is accepted: the problems of the order explain it. */
public record Recipient(
        @Nullable String name,
        @Nullable String company,
        @Nullable String line1,
        @Nullable String line2,
        @Nullable String postalCode,
        @Nullable String city,
        @Nullable String state,
        @Nullable String country,
        @Nullable String phone,
        @Nullable String email) {
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private @Nullable String name;
        private @Nullable String company;
        private @Nullable String line1;
        private @Nullable String line2;
        private @Nullable String postalCode;
        private @Nullable String city;
        private @Nullable String state;
        private @Nullable String country;
        private @Nullable String phone;
        private @Nullable String email;

        private Builder() {}

        public Builder name(String name) {
            this.name = name;

            return this;
        }

        public Builder company(String company) {
            this.company = company;

            return this;
        }

        public Builder line1(String line1) {
            this.line1 = line1;

            return this;
        }

        public Builder line2(String line2) {
            this.line2 = line2;

            return this;
        }

        public Builder postalCode(String postalCode) {
            this.postalCode = postalCode;

            return this;
        }

        public Builder city(String city) {
            this.city = city;

            return this;
        }

        /** Two letters, for the United States and Canada. */
        public Builder state(String state) {
            this.state = state;

            return this;
        }

        /** Two letters, such as "FR". */
        public Builder country(String country) {
            this.country = country;

            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;

            return this;
        }

        public Builder email(String email) {
            this.email = email;

            return this;
        }

        public Recipient build() {
            return new Recipient(name, company, line1, line2, postalCode, city, state, country, phone, email);
        }
    }
}
