package com.shiplico.service;

import com.shiplico.ApiClient;
import com.shiplico.Page;
import com.shiplico.model.Order;
import com.shiplico.model.OrderParams;
import java.util.Map;

/** Sends and reads the orders. */
public final class OrderService {
    private final ApiClient api;

    public OrderService(ApiClient api) {
        this.api = api;
    }

    /**
     * Creates the order, or updates it if it exists. Sending the same order twice changes nothing.
     *
     * @param id the identifier of the order in the shop, without a slash
     */
    public Order send(String id, OrderParams order) {
        return api.request("PUT", "/orders/" + ApiClient.encode(id), order, Order.class);
    }

    public Order retrieve(String id) {
        return api.request("GET", "/orders/" + ApiClient.encode(id), null, Order.class);
    }

    public Page<Order> list() {
        return list(Map.of());
    }

    /**
     * @param filters status, reference, page and itemsPerPage (up to 200)
     */
    public Page<Order> list(Map<String, ?> filters) {
        return api.page("/orders", filters, Order.class);
    }
}
