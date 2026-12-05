package com.thriveq.crm.notifications_api.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.thriveq.crm.notifications_api.dto.CreateNotificationRequest;
import com.thriveq.crm.notifications_api.service.NotificationService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController 
@RequestMapping ("/api/v1/notifications")
@RequiredArgsConstructor 
public class NotificationController {

    private final NotificationService notificationService;
    
    @PostMapping ("")
    public Mono<Void> createNotification(CreateNotificationRequest request) {
        return notificationService.createNotification(request);
    }
}
