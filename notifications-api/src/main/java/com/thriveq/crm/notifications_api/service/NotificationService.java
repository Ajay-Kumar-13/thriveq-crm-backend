package com.thriveq.crm.notifications_api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.thriveq.crm.notifications_api.constants.Events;
import com.thriveq.crm.notifications_api.dto.CreateNotificationRequest;
import com.thriveq.crm.notifications_api.dto.NotificationEvent;
import com.thriveq.crm.notifications_api.dto.Template;
import com.thriveq.crm.notifications_api.exception.ApplicationException;
import com.thriveq.crm.notifications_api.exception.ErrorCode;
import com.thriveq.crm.notifications_api.model.Notification;
import com.thriveq.crm.notifications_api.model.NotificationOutbox;
import com.thriveq.crm.notifications_api.repository.NotificationOutboxRepository;
import com.thriveq.crm.notifications_api.repository.NotificationRepository;

import io.r2dbc.postgresql.codec.Json;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service 
@RequiredArgsConstructor 
@Slf4j 
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationOutboxRepository notificationOutboxRepository;
    private final TransactionalOperator transactionalOperator;

    @Qualifier("notificationTemplateWebClient")
    private final WebClient notificationTemplateWebClient;

    private final JsonMapper jsonMapper;

    public Mono<Template> getNotificationTemplate(UUID templateId, Integer version) {
        return notificationTemplateWebClient
            .get()
            .uri("/{templateId}/{version}", templateId, version)
            .retrieve()
            .bodyToMono(Template.class)
            .timeout(Duration.ofSeconds(3))
            .retryWhen(
                Retry.backoff(2, Duration.ofMillis(500))
                    .maxBackoff(Duration.ofSeconds(3))
                    .jitter(0.5)
                    .filter(ex -> ex instanceof TimeoutException || ex instanceof WebClientResponseException.ServiceUnavailable)
                    .onRetryExhaustedThrow((spec, signal) -> signal.failure())
            );
    }

    public Notification buildNotification(CreateNotificationRequest notificationRequest){
        
        Notification notification = new Notification();

        notification.setClientId(notificationRequest.clientId());
        notification.setExternalUserId(notificationRequest.externalUserId());
        notification.setTemplateId(notificationRequest.templateId());
        notification.setChannel(Json.of(jsonMapper.writeValueAsString(notificationRequest.channel())));
        notification.setPayload(Json.of(jsonMapper.writeValueAsString(notificationRequest.payload())));
        notification.setStatus(notificationRequest.status());
        notification.setPriority(notificationRequest.priority());
        
        return notification;
    }

    public NotificationOutbox buildNotificationOutbox(Notification savedNotification, CreateNotificationRequest notificationRequest, Template template) {

        log.info("Fetched template: {}", template);

        JsonNode node;
        try {
            node = jsonMapper.valueToTree(notificationRequest.payload());
        } catch (Exception e) {
            throw new ApplicationException(ErrorCode.INVALID_NOTIFICATION_PAYLOAD, "Couldn't parse the notification payload");
        }

        List<String> missingVariables = template.variables().stream().filter(variable -> !node.hasNonNull(variable)).toList();
        log.info("Missing Variables {}", missingVariables.toString());

        if (!missingVariables.isEmpty()) {
            throw new IllegalArgumentException("Missing template variables: " + missingVariables);
        }

        String strContent;

        try {
            strContent = jsonMapper.writeValueAsString(template.content());
        } catch (Exception e){
            throw new ApplicationException(ErrorCode.INVALID_NOTIFICATION_CONTENT, "Couldn't parse the notification content");
        }

        for (int i = 0; i < template.variables().size(); i++) {
            String placeholder = "{{"+template.variables().get(i)+"}}";
            strContent = strContent.replace(placeholder, node.get(template.variables().get(i)).asString());
        }


        Object payload;
        try {
            payload = jsonMapper.readValue(strContent, Object.class);
        } catch (Exception e) {
            throw new ApplicationException(ErrorCode.INVALID_NOTIFICATION_CONTENT, "Couldn't read content value as object");
        }
        log.info("Constructed payload: {}", payload);

        NotificationEvent notificationEvent = new NotificationEvent(
            UUID.randomUUID(),
            Events.NOTIFICATION_CREATED,
            Instant.now(),
            savedNotification.getId(),
            new NotificationEvent.NotificationSnapshot(
                savedNotification.getClientId(),
                savedNotification.getExternalUserId(),
                savedNotification.getTemplateId(),
                new NotificationEvent.JsonPayload(
                    jsonMapper.readTree(savedNotification.getChannel().asString())
                ),
                payload,
                savedNotification.getStatus(),
                savedNotification.getPriority()
            )
        );

        NotificationOutbox notificationOutbox = new NotificationOutbox();
        notificationOutbox.setPayload(Json.of(jsonMapper.writeValueAsString(notificationEvent)));
        notificationOutbox.setAggregateid(savedNotification.getId());
        notificationOutbox.setAggregatetype("notification-events");

        return notificationOutbox;
    }

    public Mono<Void> createNotification(CreateNotificationRequest notificationRequest) {

        return getNotificationTemplate(notificationRequest.templateId(), 1)
            .flatMap(template -> {

                // Mono.fromCallable will delay the below process untill it gets unsubscribed, this ensures that the DB will be updated only after fetching the template.
                return transactionalOperator.transactional(Mono.fromCallable(() -> buildNotification(notificationRequest)))
                    .flatMap(notification -> 
                        notificationRepository.save(notification)
                        .onErrorMap(ex -> new ApplicationException(ErrorCode.INTERNAL_SERVER_ERROR, "Failed to save the notification", ex))
                    )
                    .flatMap(savedNotification -> 
                        notificationOutboxRepository.save(buildNotificationOutbox(savedNotification, notificationRequest, template))
                        .onErrorMap(ex -> new ApplicationException(ErrorCode.INTERNAL_SERVER_ERROR, "Failed to save the notification in outbox", ex))
                    );
            })
            .then();
        
    }
}
