package com.shiplico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shiplico.model.Parcel;
import java.io.IOException;
import java.util.Map;
import org.junit.jupiter.api.Test;

final class ParcelServiceTest {
    private static final String PARCEL =
            """
            {"reference": "K7M2PQ9XWA", "order": "/orders/order%201001", "status": "labelled", "carrier": "ups",
             "carrierName": "UPS", "service": "ups_standard", "weight": 1600, "trackingNumber": "1Z999AA10123456784",
             "isReturn": false, "simulated": true, "labelledAt": "2027-01-15T10:30:00+01:00"}
            """;

    @Test
    void retrievesAParcel() throws IOException {
        try (FakeApi api = new FakeApi().answer(200, PARCEL)) {
            Parcel parcel = api.client().parcels().retrieve("K7M2PQ9XWA");

            assertEquals("/parcels/K7M2PQ9XWA", api.requests.get(0).path());
            assertEquals("order 1001", parcel.order());
            assertEquals("UPS", parcel.carrierName());
            assertEquals("1Z999AA10123456784", parcel.trackingNumber());
            assertNull(parcel.trackingPage());
            assertTrue(parcel.simulated());
        }
    }

    @Test
    void filtersTheParcels() throws IOException {
        try (FakeApi api = new FakeApi().answer(200, "{\"totalItems\": 1, \"member\": [" + PARCEL + "]}")) {
            Page<Parcel> page = api.client().parcels().list(Map.of("labelledAt[after]", "2027-01-01"));

            assertEquals(1, page.stream().count());
            assertEquals("/parcels?labelledAt%5Bafter%5D=2027-01-01", api.requests.get(0).path());
        }
    }
}
