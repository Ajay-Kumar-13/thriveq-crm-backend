package com.thriveq.crm.notifications_templates_api.model;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Table ("notification_templates")
@Data 
public class Template {
    @Id 
    private UUID id;

    private String name;
    
    @Column ("current_version")
    private Integer current_version;

    @Column ("created_at")
    private Instant createdAt;
}
