package com.thriveq.crm.notifications_api.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import com.thriveq.crm.notifications_api.constants.Events;
import com.thriveq.crm.notifications_api.dto.CreateNotificationRequest;
import com.thriveq.crm.notifications_api.dto.NotificationEvent;
import com.thriveq.crm.notifications_api.model.Notification;
import com.thriveq.crm.notifications_api.model.NotificationOutbox;
import com.thriveq.crm.notifications_api.repository.NotificationOutboxRepository;
import com.thriveq.crm.notifications_api.repository.NotificationRepository;

import io.r2dbc.postgresql.codec.Json;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Service 
@RequiredArgsConstructor 
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationOutboxRepository notificationOutboxRepository;
    private final WebClient notificationTemplateWebClient;
    private final JsonMapper jsonMapper;

    @Transactional 
    public Mono<Void> createNotification(CreateNotificationRequest notificationRequest) {

        Notification notification = new Notification();

        notification.setClientId(notificationRequest.clientId());
        notification.setExternalUserId(notificationRequest.externalUserId());
        notification.setTemplateId(notificationRequest.templateId());
        notification.setChannel(Json.of(jsonMapper.writeValueAsString(notificationRequest.channel())));
        notification.setPayload(Json.of(jsonMapper.writeValueAsString(notificationRequest.payload())));
        notification.setStatus(notificationRequest.status());
        notification.setPriority(notificationRequest.priority());

        return notificationRepository.save(notification)
                .flatMap(savedNotification -> {

                    NotificationEvent notificationEvent = new NotificationEvent(
                        UUID.randomUUID(),
                        Events.NOTIFICATION_CREATED,
                        Instant.now(),
                        savedNotification.getId(),
                        new NotificationEvent.NotificationSnapshot(
                            savedNotification.getClientId(),
                            savedNotification.getExternalUserId(),
                            savedNotification.getTemplateId(),
                            savedNotification.getChannel(),
                            notificationRequest.payload(),
                            savedNotification.getStatus(),
                            savedNotification.getPriority()
                        )
                    );

                    NotificationOutbox notificationOutbox = new NotificationOutbox();
                    notificationOutbox.setPayload(Json.of(jsonMapper.writeValueAsString(notificationEvent)));
                    notificationOutbox.setAggregateid(savedNotification.getId());
                    notificationOutbox.setAggregatetype("notification-events");
                    return notificationOutboxRepository.save(notificationOutbox);
                })
                .then();
    }
}
