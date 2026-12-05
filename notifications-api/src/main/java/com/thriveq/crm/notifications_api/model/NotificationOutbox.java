package com.thriveq.crm.notifications_api.model;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data 
@Table ("notification_outbox")
public class NotificationOutbox {
    @Id 
    private UUID id;

    private Object payload;

    private UUID aggregateid;

    private String aggregatetype;

    @Column ("created_at")
    private Instant createdAt;
}
