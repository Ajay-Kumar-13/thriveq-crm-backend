package com.thriveq.crm.notifications_api.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service 
@RequiredArgsConstructor 
public class ReactiveEmailService {
    private final JavaMailSender javaMailSender;

    public Mono<Void> sendEmail(String to, String subject, String body) {
        return Mono.fromRunnable(() -> {
            var message = new org.springframework.mail.SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            javaMailSender.send(message);
        })
        .subscribeOn(Schedulers.boundedElastic())
        .then();
    }
}
