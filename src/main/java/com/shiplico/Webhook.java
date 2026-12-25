package com.shiplico;

import com.fasterxml.jackson.databind.JsonNode;
import com.shiplico.exception.SignatureVerificationException;
import com.shiplico.model.WebhookEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.function.Function;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.jspecify.annotations.Nullable;

/**
 * Checks and reads the messages of Shiplico.
 *
 * @see <a href="https://github.com/standard-webhooks/standard-webhooks/blob/main/spec/standard-webhooks.md">Standard
 *     Webhooks</a>
 */
public final class Webhook {
    public static final Duration DEFAULT_TOLERANCE = Duration.ofMinutes(5);

    private Webhook() {}

    /**
     * Refuses a message that is more than five minutes old.
     *
     * @param payload the body exactly as you received it
     * @param header gives a header of the request, such as {@code request::getHeader} in a servlet
     * @param secret starts with "whsec_"
     */
    public static WebhookEvent constructEvent(
            byte[] payload, Function<String, @Nullable String> header, String secret) {
        return constructEvent(payload, header, secret, DEFAULT_TOLERANCE);
    }

    /**
     * @param tolerance the age of the oldest message to accept
     */
    public static WebhookEvent constructEvent(
            byte[] payload, Function<String, @Nullable String> header, String secret, Duration tolerance) {
        String id = header.apply("Webhook-Id");
        String timestamp = header.apply("Webhook-Timestamp");
        String signatures = header.apply("Webhook-Signature");
        if (id == null || signatures == null || timestamp == null || !timestamp.matches("\\d{1,12}")) {
            throw new SignatureVerificationException("A header of the signature is missing.");
        }

        byte[] expected = sign(id + "." + timestamp + ".", payload, secret);
        boolean isValid = false;
        for (String signature : signatures.split(" ")) {
            isValid |= MessageDigest.isEqual(expected, signature.getBytes(StandardCharsets.UTF_8));
        }
        if (!isValid) {
            throw new SignatureVerificationException("The signature does not match the message.");
        }
        Instant sentAt = Instant.ofEpochSecond(Long.parseLong(timestamp));
        if (Duration.between(sentAt, Instant.now()).abs().compareTo(tolerance) > 0) {
            throw new SignatureVerificationException("The message is too old.");
        }

        try {
            JsonNode message = ApiClient.JSON.readTree(payload);

            return new WebhookEvent(
                    id,
                    message.path("type").asText(),
                    OffsetDateTime.parse(message.path("timestamp").asText()),
                    message.path("data"));
        } catch (IOException exception) {
            throw new SignatureVerificationException("The message is not readable.");
        }
    }

    private static byte[] sign(String prefix, byte[] payload, String secret) {
        byte[] key;
        try {
            key = Base64.getDecoder().decode(secret.startsWith("whsec_") ? secret.substring(6) : secret);
        } catch (IllegalArgumentException exception) {
            key = new byte[0];
        }
        // Anyone can sign with an empty secret.
        if (key.length == 0) {
            throw new SignatureVerificationException("The secret is empty or badly copied.");
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            mac.update(prefix.getBytes(StandardCharsets.UTF_8));

            return ("v1," + Base64.getEncoder().encodeToString(mac.doFinal(payload))).getBytes(StandardCharsets.UTF_8);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
