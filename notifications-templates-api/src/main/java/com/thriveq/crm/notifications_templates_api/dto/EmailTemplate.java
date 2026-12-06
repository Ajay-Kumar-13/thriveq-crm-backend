package com.thriveq.crm.notifications_templates_api.dto;

import jakarta.validation.constraints.NotNull;

public record EmailTemplate(
    @NotNull 
    String subject,

    @NotNull 
    String body,

    @NotNull
    String to
) {
    
}
