package com.shiplico.service;

import com.shiplico.ApiClient;
import com.shiplico.model.WebhookEndpoint;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Manages the addresses that receive the events of the shop. */
public final class WebhookEndpointService {
    private static final String PATH = "/webhook-endpoints";

    private final ApiClient api;

    public WebhookEndpointService(ApiClient api) {
        this.api = api;
    }

    /** The answer holds the secret. The API does not give it again. */
    public WebhookEndpoint create(String url, Collection<String> events) {
        return api.request("POST", PATH, Map.of("url", url, "events", events), WebhookEndpoint.class);
    }

    public WebhookEndpoint retrieve(String id) {
        return api.request("GET", path(id), null, WebhookEndpoint.class);
    }

    /** Replaces the address and its events. A paused address starts again. */
    public WebhookEndpoint update(String id, String url, Collection<String> events) {
        return api.request("PUT", path(id), Map.of("url", url, "events", events), WebhookEndpoint.class);
    }

    public void delete(String id) {
        api.request("DELETE", path(id));
    }

    public List<WebhookEndpoint> list() {
        return api.page(PATH, Map.of(), WebhookEndpoint.class).items();
    }

    private static String path(String id) {
        return PATH + "/" + ApiClient.encode(id);
    }
}
