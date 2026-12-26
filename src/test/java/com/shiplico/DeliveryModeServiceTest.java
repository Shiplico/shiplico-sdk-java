package com.shiplico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.shiplico.model.DeliveryMode;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

final class DeliveryModeServiceTest {
    private static final String ANSWER =
            """
            {"totalItems": 1, "member": [{"@type": "DeliveryMode", "id": "01a2b37d-e983-759f-9665-cf30719afbec",
             "name": "Express delivery", "carrier": "ups", "carrierName": "UPS", "service": "ups_standard",
             "currency": "EUR", "freeFrom": 6000, "prices": [
               {"country": "FR", "maxWeight": 30000, "amount": 1990},
               {"country": "FR", "maxWeight": 1000, "amount": 990},
               {"country": "RE", "maxWeight": 1000, "amount": 2490}]}]}
            """;

    @Test
    void listsTheDeliveryModes() throws IOException {
        try (FakeApi api = new FakeApi().answer(200, ANSWER)) {
            List<DeliveryMode> modes = api.client().deliveryModes().list();

            assertEquals(1, modes.size());
            assertEquals("Express delivery", modes.get(0).name());
            assertEquals("UPS", modes.get(0).carrierName());
            assertNull(modes.get(0).description());
            assertEquals("/delivery-modes", api.requests.get(0).path());
        }
    }

    @Test
    void givesThePriceOfACart() throws IOException {
        try (FakeApi api = new FakeApi().answer(200, ANSWER)) {
            DeliveryMode mode = api.client().deliveryModes().list().get(0);

            assertEquals(990, mode.priceFor("FR", null, 1000, 5999));
            assertEquals(1990, mode.priceFor("fr", "76600", 1001, 0));
            assertEquals(0, mode.priceFor("FR", null, 100, 6000));
            assertEquals(2490, mode.priceFor("FR", "97400", 100, 0));
            assertNull(mode.priceFor("FR", "97133", 100, 0));
            assertNull(mode.priceFor("FR", null, 30001, 0));
            assertNull(mode.priceFor("CH", null, 100, 9000));
        }
    }
}
