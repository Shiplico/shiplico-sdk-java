package com.shiplico.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.OffsetDateTime;

/**
 * A message that Shiplico sent to your server.
 *
 * @param id stays the same when Shiplico sends the message again
 */
public record WebhookEvent(String id, String type, OffsetDateTime timestamp, JsonNode data) {
    public static final String LABEL_CREATED = "label.created";
    public static final String LABEL_REFUSED = "label.refused";
    public static final String LABEL_CANCELLED = "label.cancelled";
    public static final String RETURN_CREATED = "return.created";
    public static final String BATCH_COMPLETED = "batch.completed";
    public static final String DELIVERY_MODES_UPDATED = "delivery_modes.updated";
    public static final String PING = "ping";
}
