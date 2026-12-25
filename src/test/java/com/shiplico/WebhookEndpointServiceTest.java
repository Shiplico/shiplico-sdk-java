package com.shiplico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.shiplico.model.WebhookEndpoint;
import com.shiplico.model.WebhookEvent;
import com.shiplico.service.WebhookEndpointService;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

final class WebhookEndpointServiceTest {
    private static final String ENDPOINT =
            """
            {"id": "01a2ae44", "url": "https://shop.example.com/hook", "events": ["label.created"], "paused": false}
            """;

    @Test
    void managesTheAddresses() throws IOException {
        try (FakeApi api = new FakeApi()
                .answer(201, ENDPOINT.replace("}", ", \"secret\": \"whsec_c2VjcmV0\"}"))
                .answer(200, "{\"totalItems\": 1, \"member\": [" + ENDPOINT + "]}")
                .answer(200, ENDPOINT)
                .answer(200, ENDPOINT)
                .answer(204, "")) {
            WebhookEndpointService endpoints = api.client().webhookEndpoints();
            String url = "https://shop.example.com/hook";
            List<String> events = List.of(WebhookEvent.LABEL_CREATED);

            WebhookEndpoint created = endpoints.create(url, events);
            assertEquals("whsec_c2VjcmV0", created.secret());
            assertFalse(created.toString().contains("whsec_"));
            assertNull(endpoints.list().get(0).secret());
            assertNull(endpoints.retrieve("01a2ae44").deliveredAt());
            assertFalse(endpoints.update("01a2ae44", url, events).paused());
            endpoints.delete("01a2ae44");

            assertEquals(
                    List.of(
                            "POST /webhook-endpoints",
                            "GET /webhook-endpoints",
                            "GET /webhook-endpoints/01a2ae44",
                            "PUT /webhook-endpoints/01a2ae44",
                            "DELETE /webhook-endpoints/01a2ae44"),
                    api.requests.stream()
                            .map(request -> request.method() + " " + request.path())
                            .toList());
        }
    }
}
