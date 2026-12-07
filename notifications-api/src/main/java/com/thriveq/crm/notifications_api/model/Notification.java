package com.thriveq.crm.notifications_api.model;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import io.r2dbc.postgresql.codec.Json;
import lombok.Data;

@Data 
@Table ("notifications")
public class Notification {
    
    @Id 
    private UUID id;

    @Column ("client_id")
    private UUID clientId;

    @Column ("external_user_id")
    private String externalUserId;

    @Column ("template_id")
    private UUID templateId;

    private Object channel;

    private Json payload;

    private String status;

    private String priority;

    @Column ("created_at")
    private Instant createdAt;
}
