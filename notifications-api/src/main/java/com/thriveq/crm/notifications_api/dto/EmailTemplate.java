package com.thriveq.crm.notifications_api.dto;

public record EmailTemplate(
   
    String subject,
    String body,
    String to
) {
    
}
