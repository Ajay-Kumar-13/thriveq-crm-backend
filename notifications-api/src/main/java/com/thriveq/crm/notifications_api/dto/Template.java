package com.thriveq.crm.notifications_api.dto;

import java.util.List;
import java.util.UUID;

public record Template(
    UUID id,
    String name,
    Channel channel,
    Object content,
    List<String> variables,
    Integer version
) {
    public record Channel(
        Boolean email
    ) {

    }
}
