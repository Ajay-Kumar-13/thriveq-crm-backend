package com.thriveq.crm.notifications_api.dto;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateNotificationRequest(
    UUID clientId,
    String externalUserId,
    UUID templateId,

    @Valid 
    Channel channel,

    @Valid 
    Payload payload,

    String status,

    String priority
) {
    public record Channel(
        @NotNull 
        Boolean email
    ) {

    }

    public record Payload(
        @NotNull 
        String subject,

        @NotNull 
        String body,

        @NotNull 
        String email
    ) {

    }
}
