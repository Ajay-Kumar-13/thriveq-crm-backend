package com.thriveq.crm.leads_api.dto;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateLeadRequest (

    @NotBlank(message = "name is required")
    String name,

    @NotBlank(message = "company is required")
    String company,

    @NotBlank(message = "email is required")
    @Email(message = "Invalid email address")
    String email,

    String stage,
    
    UUID owner_id
){};