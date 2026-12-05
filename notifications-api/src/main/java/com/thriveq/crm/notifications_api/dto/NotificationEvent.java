package com.thriveq.crm.notifications_api.dto;

import java.time.Instant;
import java.util.UUID;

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
        CreateNotificationRequest.Payload payload,
        String status,
        String priority
    ) {}
}
