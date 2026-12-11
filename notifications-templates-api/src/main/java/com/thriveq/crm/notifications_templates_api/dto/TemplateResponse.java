package com.thriveq.crm.notifications_templates_api.dto;

import java.util.UUID;

public record TemplateResponse(
    UUID id,
    String name,
    Channel channel,
    Object content,
    String[] variables,
    Integer version
) {
    public record Channel(
        Boolean email
    ) {

    }
}
