package com.shiplico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.shiplico.exception.ApiConnectionException;
import com.shiplico.exception.ApiException;
import com.shiplico.exception.AuthenticationException;
import com.shiplico.exception.InvalidRequestException;
import com.shiplico.exception.RateLimitException;
import com.shiplico.exception.Violation;
import com.shiplico.model.OrderParams;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

final class ErrorTest {
    private static final OrderParams PARAMS = OrderParams.builder("CMD-1001").build();

    @ParameterizedTest
    @CsvSource({
        "400, InvalidRequestException",
        "401, AuthenticationException",
        "403, PermissionException",
        "404, NotFoundException",
        "409, ConflictException",
        "422, InvalidRequestException",
        "429, RateLimitException",
        "418, ApiException"
    })
    void givesItsOwnExceptionToEachStatus(int status, String name) throws IOException {
        try (FakeApi api = new FakeApi().answer(status, "{\"detail\": \"Because.\"}", Map.of("Retry-After", "60"))) {
            ApiException exception =
                    assertThrows(ApiException.class, () -> api.client().orders().retrieve("1001"));

            assertEquals(name, exception.getClass().getSimpleName());
            assertEquals("Because.", exception.getMessage());
            assertEquals(status, exception.status());
        }
    }

    @Test
    void namesTheRefusedField() throws IOException {
        String violation = "{\"propertyPath\": \"reference\", \"message\": \"This value should not be blank.\"}";
        try (FakeApi api = new FakeApi().answer(422, "{\"violations\": [" + violation + "]}")) {
            InvalidRequestException exception = assertThrows(
                    InvalidRequestException.class, () -> api.client().orders().send("1001", PARAMS));

            assertEquals(
                    List.of(new Violation("reference", "This value should not be blank.")), exception.violations());
        }
    }

    @Test
    void readsAnErrorThatIsAText() throws IOException {
        try (FakeApi api = new FakeApi().answer(401, "Not privileged to request the resource.")) {
            AuthenticationException exception = assertThrows(
                    AuthenticationException.class, () -> api.client().orders().list());

            assertEquals("The API answered with the status 401.", exception.getMessage());
        }
    }

    @Test
    void triesAgainAfterAFailure() throws IOException {
        try (FakeApi api = new FakeApi().answer(503, "").answer(500, "").answer(200, FakeApi.ORDER)) {
            assertEquals("1001", api.client().orders().send("1001", PARAMS).id());
            assertEquals(List.of(Duration.ofMillis(500), Duration.ofSeconds(1)), api.delays);
            assertEquals("{\"reference\":\"CMD-1001\"}", api.requests.get(2).body());
        }
    }

    @Test
    void stopsAfterTheLastAttempt() throws IOException {
        FakeApi api = new FakeApi();
        ShiplicoClient client = api.client();
        api.close();

        assertThrows(ApiConnectionException.class, () -> client.orders().retrieve("1001"));
        assertEquals(2, api.delays.size());
    }

    @Test
    void doesNotSendACreationTwice() throws IOException {
        try (FakeApi api = new FakeApi().answer(500, "")) {
            assertThrows(
                    ApiException.class,
                    () -> api.client().webhookEndpoints().create("https://shop.example.com/hook", List.of()));
            assertEquals(1, api.requests.size());
        }
    }

    @Test
    void waitsForTheTimeThatTheApiAsks() throws IOException {
        try (FakeApi api =
                new FakeApi().answer(429, "", Map.of("Retry-After", "3")).answer(200, FakeApi.ORDER)) {
            api.client().orders().retrieve("1001");

            assertEquals(List.of(Duration.ofSeconds(3)), api.delays);
        }
    }

    @Test
    void doesNotHoldAPageForALongTime() throws IOException {
        try (FakeApi api = new FakeApi().answer(429, "", Map.of("Retry-After", "42"))) {
            RateLimitException exception = assertThrows(
                    RateLimitException.class, () -> api.client().orders().retrieve("1001"));

            assertEquals(42, exception.retryAfter());
            assertEquals(List.of(), api.delays);
        }
    }
}
