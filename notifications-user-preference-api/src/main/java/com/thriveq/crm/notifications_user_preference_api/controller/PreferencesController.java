package com.thriveq.crm.notifications_user_preference_api.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.thriveq.crm.notifications_user_preference_api.dto.CreateUserPreferenceRequest;
import com.thriveq.crm.notifications_user_preference_api.service.PreferenceService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController 
@RequestMapping ("/api/v1/preferences")
@RequiredArgsConstructor 
public class PreferencesController {

    private final PreferenceService preferenceService;
    
    @PostMapping ("")
    public Mono<Void> createUserPreference(@RequestBody CreateUserPreferenceRequest request) {
        return preferenceService.createUserPreference(request);
    }
}
