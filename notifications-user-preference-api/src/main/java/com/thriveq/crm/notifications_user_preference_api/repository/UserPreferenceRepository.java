package com.thriveq.crm.notifications_user_preference_api.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.thriveq.crm.notifications_user_preference_api.model.UserPreference;

@Repository 
public interface UserPreferenceRepository extends R2dbcRepository<UserPreference, UUID> {
    
}
