package com.thriveq.crm.notifications_api.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.thriveq.crm.notifications_api.dto.CreateNotificationRequest;
import com.thriveq.crm.notifications_api.service.NotificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController 
@RequestMapping ("/api/v1/notifications")
@RequiredArgsConstructor 
public class NotificationController {

    private final NotificationService notificationService;
    
    @PostMapping ("")
    public Mono<Void> createNotification(@Valid @RequestBody CreateNotificationRequest request) {
        return notificationService.createNotification(request);
    }
}
