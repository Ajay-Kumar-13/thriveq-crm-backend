package com.thriveq.crm.notifications_api.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.thriveq.crm.notifications_api.constants.Events;
import com.thriveq.crm.notifications_api.dto.DebeziumJsonEnvelope;
import com.thriveq.crm.notifications_api.dto.NotificationEvent;
import com.thriveq.crm.notifications_api.service.ReactiveEmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Component 
@RequiredArgsConstructor 
@Slf4j
public class NotificationConsumer {

    private final ReactiveEmailService reactiveEmailService;
    private final JsonMapper jsonMapper;
    
    @KafkaListener (topics = "notification-events", groupId = "notifications-activity")
    public Mono<Void> handleNotificationEvent(DebeziumJsonEnvelope envelope) {
        NotificationEvent notificationEvent = jsonMapper.readValue(envelope.payload(), NotificationEvent.class);
        
        switch (notificationEvent.eventType()) {
            case Events.NOTIFICATION_CREATED:
                return reactiveEmailService.sendEmail(
                    notificationEvent.data().payload().email(),
                    notificationEvent.data().payload().subject(),
                    notificationEvent.data().payload().body()
                )
                .doOnSuccess(v -> log.info("Email sent for notification id={}", notificationEvent.notificationId()));

            default:
                log.warn("Ignoring unsupported notification event type={} id={}",
                        notificationEvent.eventType(), notificationEvent.eventId());
                return Mono.empty();
        }
    }
}
