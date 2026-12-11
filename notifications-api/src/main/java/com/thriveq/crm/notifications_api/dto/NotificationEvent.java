package com.thriveq.crm.notifications_api.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonValue;
import tools.jackson.databind.JsonNode;

public record NotificationEvent(
    UUID eventId,
    String eventType,
    Instant timestamp,
    UUID notificationId,
    NotificationSnapshot data
) {
    public record NotificationSnapshot(
        UUID clientId,
        String externalUserId,
        UUID templateId,
        Object channel,
        Object payload,
        String status,
        String priority
    ) {}

    public record JsonPayload(JsonNode value) {
        @JsonValue
        public JsonNode jsonValue() {
            return value;
        }
    }
}
