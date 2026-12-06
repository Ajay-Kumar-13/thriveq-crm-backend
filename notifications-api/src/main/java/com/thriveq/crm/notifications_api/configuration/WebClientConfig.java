package com.thriveq.crm.notifications_api.configuration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration 
public class WebClientConfig {
    @Bean 
    @Qualifier ("notificationTemplateWebClient")
    public WebClient notificationTemplateWebClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder
                .baseUrl("http://localhost:8086/api/v1/templates")
                .defaultHeader("x-user-id", "11111111-1111-1111-1111-111111111111")
                .defaultHeader("x-user-roles", "ADMIN")
                .build();
    }
}
