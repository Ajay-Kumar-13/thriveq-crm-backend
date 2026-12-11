package com.thriveq.crm.notifications_user_preference_api.service;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.thriveq.crm.notifications_user_preference_api.dto.CreateUserPreferenceRequest;
import com.thriveq.crm.notifications_user_preference_api.model.UserPreference;
import com.thriveq.crm.notifications_user_preference_api.repository.UserPreferenceRepository;

import io.r2dbc.postgresql.codec.Json;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Service 
@RequiredArgsConstructor 
public class PreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final JsonMapper jsonMapper;
    
    public Mono<Void> createUserPreference(CreateUserPreferenceRequest request) {
        UserPreference userPreference = new UserPreference();
        userPreference.setClientId(request.clientId());
        userPreference.setExternalUserId(request.externalUserId());

        userPreference.setPreferences(Json.of(jsonMapper.writeValueAsString(request.preferences())));
        userPreference.setUpdatedAt(Instant.now());
        
        return userPreferenceRepository.save(userPreference).then();
    }
}
