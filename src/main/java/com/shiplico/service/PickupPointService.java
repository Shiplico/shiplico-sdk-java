package com.shiplico.service;

import com.shiplico.ApiClient;
import com.shiplico.model.PickupPoint;
import java.util.List;
import java.util.Map;

/** Finds the pickup points near a buyer. */
public final class PickupPointService {
    private final ApiClient api;

    public PickupPointService(ApiClient api) {
        this.api = api;
    }

    /**
     * Finds the open points near an address, with the contract of the merchant.
     *
     * @param search deliveryMode, country, postalCode, city (optional) and weight in grams (optional). A delivery rule
     *     must link the delivery mode to a service with a pickup point
     */
    public List<PickupPoint> list(Map<String, ?> search) {
        return api.page("/pickup-points", search, PickupPoint.class).items();
    }
}
