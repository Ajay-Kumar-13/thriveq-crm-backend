package com.thriveq.crm.notifications_user_preference_api.dto;

import java.util.UUID;

public record CreateUserPreferenceRequest(
    UUID clientId,
    String externalUserId,
    Preferences preferences
) {
    public record Preferences(
        Boolean email
    ) {

    }
}
