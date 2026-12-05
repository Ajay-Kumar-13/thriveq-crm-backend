package com.thriveq.crm.notifications_api.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.thriveq.crm.notifications_api.constants.Events;
import com.thriveq.crm.notifications_api.dto.DebeziumJsonEnvelope;
import com.thriveq.crm.notifications_api.dto.NotificationEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@Component 
@RequiredArgsConstructor 
@Slf4j
public class NotificationConsumer {

    private final JavaMailSender javaMailSender;
    private final JsonMapper jsonMapper;
    
    @KafkaListener (topics = "notification-events", groupId = "notifications-activity")
    public void handleNotificationEvent(DebeziumJsonEnvelope envelope) {
        NotificationEvent notificationEvent = jsonMapper.readValue(envelope.payload(), NotificationEvent.class);
        log.info("Received notification event id={} type={}",
                notificationEvent.eventId(), notificationEvent.eventType());
        switch (notificationEvent.eventType()) {
            case Events.NOTIFICATION_CREATED:
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(notificationEvent.data().payload().email());
                message.setSubject(notificationEvent.data().payload().subject());
                message.setText(notificationEvent.data().payload().body());
                log.info("Sending email for notification id={}", notificationEvent.notificationId());
                javaMailSender.send(message);
                log.info("Email sent for notification id={}", notificationEvent.notificationId());
                break;
            default:
                log.warn("Ignoring unsupported notification event type={} id={}",
                        notificationEvent.eventType(), notificationEvent.eventId());
                break;
        }
    }
}
