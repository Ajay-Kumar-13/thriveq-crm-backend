package com.thriveq.crm.leads_api.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record CreateCommentRequest (

    @NotBlank(message = "comment is required")
    String comment,

    @NotBlank(message = "author id is required")
    UUID authorId
){}
