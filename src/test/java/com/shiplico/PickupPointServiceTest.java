package com.shiplico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shiplico.model.PickupPoint;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

final class PickupPointServiceTest {
    @Test
    void findsThePickupPoints() throws IOException {
        String answer =
                """
                {"totalItems": 1, "member": [{"id": "012345", "network": "mondial_relay", "name": "Tabac du Port",
                 "address": "3 Quai", "postalCode": "76600", "city": "Le Havre", "latitude": 49.4938}]}
                """;
        try (FakeApi api = new FakeApi().answer(200, answer)) {
            List<PickupPoint> points = api.client()
                    .pickupPoints()
                    .list(Map.of("deliveryMode", "Pickup", "country", "FR", "postalCode", "76600"));

            assertEquals(1, points.size());
            assertEquals("012345", points.get(0).id());
            assertEquals("mondial_relay", points.get(0).network());
            assertEquals(49.4938, points.get(0).latitude());
            assertNull(points.get(0).longitude());
            assertTrue(api.requests.get(0).path().startsWith("/pickup-points?"));
        }
    }
}
