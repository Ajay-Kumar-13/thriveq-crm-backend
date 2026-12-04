package com.thriveq.crm.notifications_user_preference_api.model;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data 
@Table ("user_notification_preferences")
public class UserPreference {
    @Id 
    private UUID id;

    @Column ("client_id")
    private UUID clientId;

    @Column ("external_user_id")
    private String externalUserId;

    private Object preferences;
    
    private Instant updatedAt;
}
