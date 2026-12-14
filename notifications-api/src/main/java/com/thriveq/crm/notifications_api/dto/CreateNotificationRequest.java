package com.thriveq.crm.notifications_api.dto;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateNotificationRequest(

    @NotNull
    UUID clientId,

    @NotNull
    String externalUserId,

    @NotNull
    UUID templateId,

    @Valid 
    Channel channel,

    @NotNull
    Object payload,

    @NotNull
    String status,

    @NotNull
    String priority
) {
    public record Channel(

        @NotNull 
        Boolean email
    ) {

    }
}
