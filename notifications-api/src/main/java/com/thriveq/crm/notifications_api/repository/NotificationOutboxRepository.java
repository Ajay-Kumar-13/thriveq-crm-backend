package com.thriveq.crm.notifications_api.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.thriveq.crm.notifications_api.model.NotificationOutbox;

@Repository
public interface NotificationOutboxRepository extends R2dbcRepository<NotificationOutbox, UUID>{
    
}
