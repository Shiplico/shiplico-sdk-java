package com.shiplico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shiplico.model.Article;
import com.shiplico.model.Order;
import com.shiplico.model.OrderParams;
import com.shiplico.model.Recipient;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

final class OrderServiceTest {
    @Test
    void sendsAnOrder() throws IOException {
        try (FakeApi api = new FakeApi().answer(201, FakeApi.ORDER)) {
            Order order = api.client()
                    .orders()
                    .send(
                            "order 1001",
                            OrderParams.builder("CMD-1001")
                                    .placedAt(OffsetDateTime.parse("2027-01-15T10:30:00+01:00"))
                                    .recipient(Recipient.builder().city("Orléans").build())
                                    .articles(List.of(Article.builder("Soap")
                                            .quantity(2)
                                            .unitPrice(650)
                                            .build()))
                                    .currency("EUR")
                                    .shippingPrice(1290)
                                    .build());

            FakeApi.Request request = api.requests.get(0);
            assertEquals("PUT", request.method());
            assertEquals("/orders/order%201001", request.path());
            assertEquals(List.of("Bearer shiplico_test"), request.headers().get("Authorization"));
            assertEquals(List.of("application/ld+json"), request.headers().get("Content-type"));
            assertEquals(List.of("fr"), request.headers().get("Accept-language"));
            assertEquals(
                    ApiClient.JSON.readTree(
                            """
                            {"reference": "CMD-1001", "placedAt": "2027-01-15T10:30:00+01:00", "recipient": {"city": "Orléans"},
                            "articles": [{"name": "Soap", "quantity": 2, "unitPrice": 650}], "currency": "EUR", "shippingPrice": 1290}
                            """),
                    ApiClient.JSON.readTree(request.body()));

            assertEquals("blocked", order.status());
            assertEquals(List.of("K7M2PQ9XWA"), order.parcels());
            assertEquals("phone_missing", order.problems().get(0).code());
            assertEquals(OffsetDateTime.parse("2027-01-15T10:30:00+01:00"), order.placedAt());
        }
    }

    @Test
    void retrievesAnOrder() throws IOException {
        try (FakeApi api = new FakeApi().answer(200, FakeApi.ORDER)) {
            assertEquals("1001", api.client().orders().retrieve("1001").id());
            assertEquals("GET", api.requests.get(0).method());
        }
    }

    @Test
    void goesThroughAllThePagesOfAList() throws IOException {
        String next = "/orders?status=blocked&itemsPerPage=1&page=2";
        String second = FakeApi.ORDER.replace("\"1001\"", "\"1002\"");
        try (FakeApi api = new FakeApi()
                .answer(200, "{\"totalItems\": 2, \"member\": [" + FakeApi.ORDER + "], \"view\": {\"next\": \"" + next + "\"}}")
                .answer(200, "{\"totalItems\": 2, \"member\": [" + second + "], \"view\": {}}")) {
            Page<Order> page =
                    api.client().orders().list(new TreeMap<>(Map.of("status", "blocked", "itemsPerPage", 1)));

            assertEquals(2, page.totalItems());
            assertEquals(1, page.items().size());
            assertTrue(api.requests.size() == 1);
            assertEquals(List.of("1001", "1002"), page.stream().map(Order::id).toList());
            assertEquals(
                    List.of("/orders?itemsPerPage=1&status=blocked", next),
                    api.requests.stream().map(FakeApi.Request::path).toList());
        }
    }
}
