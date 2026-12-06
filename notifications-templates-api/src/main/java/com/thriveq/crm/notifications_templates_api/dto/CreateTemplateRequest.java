package com.thriveq.crm.notifications_templates_api.dto;

import java.util.Map;

public record CreateTemplateRequest(
    String name,
    Channel channel,
    Map<String, Object> content,
    Integer version,
    String[] variables
) {
    public record Channel(
        Boolean email
    ) {

    }
}
