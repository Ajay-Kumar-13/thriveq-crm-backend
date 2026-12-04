package com.thriveq.crm.notifications_templates_api.dto;

import java.util.UUID;

public record TemplateResponse(
    UUID id,
    String name,
    Channel channel,
    String content,
    Integer version
) {
    public record Channel(
        Boolean email
    ) {

    }
}
