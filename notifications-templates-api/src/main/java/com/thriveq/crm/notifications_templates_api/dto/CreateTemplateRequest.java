package com.thriveq.crm.notifications_templates_api.dto;

public record CreateTemplateRequest(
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
