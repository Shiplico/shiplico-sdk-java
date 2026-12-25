package com.shiplico.model;

import java.time.OffsetDateTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * An address of your server that receives the events of the shop.
 *
 * @param paused Shiplico stops after several failed attempts
 * @param secret checks the signature of the messages. Only the answer to the creation contains it
 */
public record WebhookEndpoint(
        String id,
        String url,
        List<String> events,
        boolean paused,
        @Nullable OffsetDateTime deliveredAt,
        @Nullable OffsetDateTime failedAt,
        @Nullable String secret) {
    /** Leaves the secret out of the logs. */
    @Override
    public String toString() {
        return "WebhookEndpoint[id=" + id + ", url=" + url + ", events=" + events + ", paused=" + paused + "]";
    }
}
