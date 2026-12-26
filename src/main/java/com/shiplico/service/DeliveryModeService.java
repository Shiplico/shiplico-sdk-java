package com.shiplico.service;

import com.shiplico.ApiClient;
import com.shiplico.model.DeliveryMode;
import java.util.List;
import java.util.Map;

/** Reads the delivery modes of the checkout. */
public final class DeliveryModeService {
    private final ApiClient api;

    public DeliveryModeService(ApiClient api) {
        this.api = api;
    }

    /**
     * Gives the modes that the merchant offers. Keep a copy of them, and read them again when the event {@code
     * delivery_modes.updated} arrives.
     */
    public List<DeliveryMode> list() {
        return api.page("/delivery-modes", Map.of(), DeliveryMode.class).items();
    }
}
