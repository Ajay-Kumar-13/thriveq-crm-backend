package com.thriveq.crm.notifications_api.dto;

public record DebeziumJsonEnvelope(
    Object schema,
    String payload
) {}
