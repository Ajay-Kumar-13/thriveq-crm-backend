package com.thriveq.crm.notifications_api.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.thriveq.crm.notifications_api.dto.NotificationEvent;

import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor 
public class NotificationConsumer {

    private final JavaMailSender javaMailSender;
    
    @KafkaListener (topics = "notification-events", groupId = "notifications-activity")
    public void handleNotificationEvent(NotificationEvent notificationEvent) {
        switch (notificationEvent.eventType()) {
            case "NOTIFICATION_CREATED":
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(notificationEvent.data().payload().email());
                message.setSubject(notificationEvent.data().payload().subject());
                message.setText(notificationEvent.data().payload().body());
                javaMailSender.send(message);
                break;
            default:
                // Handle unknown event type
                break;
        }
    }
}
