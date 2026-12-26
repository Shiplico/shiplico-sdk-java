package com.shiplico;

import com.shiplico.service.DeliveryModeService;
import com.shiplico.service.OrderService;
import com.shiplico.service.ParcelService;
import com.shiplico.service.PickupPointService;
import com.shiplico.service.WebhookEndpointService;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/** Calls the API of Shiplico for one shop. One client can serve several threads. */
public final class ShiplicoClient {
    public static final String VERSION = "0.1.0";

    private static final String API_URL = "https://api.shiplico.example";

    private final DeliveryModeService deliveryModes;
    private final OrderService orders;
    private final ParcelService parcels;
    private final PickupPointService pickupPoints;
    private final WebhookEndpointService webhookEndpoints;

    private ShiplicoClient(ApiClient api) {
        deliveryModes = new DeliveryModeService(api);
        orders = new OrderService(api);
        parcels = new ParcelService(api);
        pickupPoints = new PickupPointService(api);
        webhookEndpoints = new WebhookEndpointService(api);
    }

    /**
     * @param apiKey the key of the shop. Keep it on your server
     */
    public static Builder builder(String apiKey) {
        return new Builder(apiKey);
    }

    public DeliveryModeService deliveryModes() {
        return deliveryModes;
    }

    public OrderService orders() {
        return orders;
    }

    public ParcelService parcels() {
        return parcels;
    }

    public PickupPointService pickupPoints() {
        return pickupPoints;
    }

    public WebhookEndpointService webhookEndpoints() {
        return webhookEndpoints;
    }

    public static final class Builder {
        final String apiKey;
        private @Nullable HttpClient httpClient;
        private String baseUrl = API_URL;
        @Nullable String locale;
        int maxRetries = 2;
        Duration timeout = Duration.ofSeconds(30);
        Consumer<Duration> sleep = Builder::pause;

        private Builder(String apiKey) {
            this.apiKey = apiKey;
        }

        /** The language of the problems: "en" or "fr". */
        public Builder locale(String locale) {
            this.locale = locale;

            return this;
        }

        /** The number of new attempts after a failure. The default is 2. */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;

            return this;
        }

        /** The time to wait for an answer. The default is 30 seconds. */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;

            return this;
        }

        /** Your own HTTP client, to set a proxy for example. */
        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;

            return this;
        }

        /** Another address of the API, for your tests. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;

            return this;
        }

        Builder sleep(Consumer<Duration> sleep) {
            this.sleep = sleep;

            return this;
        }

        public ShiplicoClient build() {
            HttpClient http = httpClient != null
                    ? httpClient
                    : HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

            return new ShiplicoClient(new ApiClient(this, baseUrl, http));
        }

        private static void pause(Duration delay) {
            try {
                Thread.sleep(delay.toMillis());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
