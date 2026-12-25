package com.shiplico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.shiplico.exception.SignatureVerificationException;
import com.shiplico.model.WebhookEvent;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

final class WebhookTest {
    private static final String SECRET = "whsec_MfKQ9r8GKYqrTwjUPD8ILPZIo2LaLaSw";
    private static final String PAYLOAD =
            "{\"type\":\"label.created\",\"timestamp\":\"2026-12-25T09:30:00+00:00\",\"data\":{\"order\":{\"id\":\"1001\"}}}";

    @Test
    void readsASignedMessage() throws GeneralSecurityException {
        WebhookEvent event = read(PAYLOAD, headers(0), SECRET);

        assertEquals("msg_1", event.id());
        assertEquals(WebhookEvent.LABEL_CREATED, event.type());
        assertEquals("1001", event.data().path("order").path("id").asText());
        assertEquals(2026, event.timestamp().getYear());
    }

    @Test
    void knowsTheSignatureOfTheSpecification() {
        Map<String, String> headers = Map.of(
                "Webhook-Id", "msg_p5jXN8AQM9LWM0D4loKWxJek",
                "Webhook-Timestamp", "1614265330",
                "Webhook-Signature", "v1,g0hM9SsE+OTPJTGt/tmIKtSyZlE3uFJELVlNIOLJ1OE=");

        assertEquals("The message is too old.", refusal("{\"test\": 2432232314}", headers, SECRET));
    }

    @Test
    void needsOneValidSignatureOnly() throws GeneralSecurityException {
        Map<String, String> headers = headers(0);
        headers.merge("Webhook-Signature", "v1,b3RoZXI=", (valid, other) -> other + " " + valid);

        assertEquals("msg_1", read(PAYLOAD, headers, SECRET).id());
    }

    @Test
    void refusesTheRest() throws GeneralSecurityException {
        String wrong = "The signature does not match the message.";
        Map<String, String> otherId = headers(0);
        otherId.put("Webhook-Id", "msg_2");
        Map<String, String> unsigned = headers(0);
        unsigned.remove("Webhook-Signature");

        assertEquals(wrong, refusal("{\"type\":\"label.refused\"}", headers(0), SECRET));
        assertEquals(wrong, refusal(PAYLOAD, otherId, SECRET));
        assertEquals(wrong, refusal(PAYLOAD, headers(0), "whsec_c2VjcmV0"));
        assertEquals("The secret is empty or badly copied.", refusal(PAYLOAD, headers(0), ""));
        assertEquals("A header of the signature is missing.", refusal(PAYLOAD, unsigned, SECRET));
        assertEquals("The message is too old.", refusal(PAYLOAD, headers(-310), SECRET));
        assertEquals("The message is too old.", refusal(PAYLOAD, headers(310), SECRET));
    }

    private static WebhookEvent read(String payload, Map<String, String> headers, String secret) {
        return Webhook.constructEvent(payload.getBytes(StandardCharsets.UTF_8), headers::get, secret);
    }

    private static String refusal(String payload, Map<String, String> headers, String secret) {
        return assertThrows(SignatureVerificationException.class, () -> read(payload, headers, secret))
                .getMessage();
    }

    private static Map<String, String> headers(int age) throws GeneralSecurityException {
        long timestamp = Instant.now().getEpochSecond() + age;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(Base64.getDecoder().decode(SECRET.substring(6)), "HmacSHA256"));
        byte[] digest = mac.doFinal(("msg_1." + timestamp + "." + PAYLOAD).getBytes(StandardCharsets.UTF_8));

        return new HashMap<>(Map.of(
                "Webhook-Id", "msg_1",
                "Webhook-Timestamp", String.valueOf(timestamp),
                "Webhook-Signature", "v1," + Base64.getEncoder().encodeToString(digest)));
    }
}
