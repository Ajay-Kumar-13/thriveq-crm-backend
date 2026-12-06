package com.thriveq.crm.notifications_templates_api.model;

import java.time.Instant;
import java.util.UUID;

import io.r2dbc.postgresql.codec.Json;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Table("notifications_template_versions") 
@Data 
public class TemplateVersion {
    @Id 
    private UUID id;

    @Column ("template_id")
    private UUID templateId;

    private String[] variables;

    private Integer version;

    private Json channel;

    private Json content;

    @Column ("created_at")
    private Instant createdAt;
}
