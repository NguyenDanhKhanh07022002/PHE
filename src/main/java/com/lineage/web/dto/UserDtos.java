package com.lineage.web.dto;

import jakarta.validation.constraints.NotBlank;

public final class UserDtos {

    private UserDtos() {}

    public record MeResponse(
            Long id,
            String email,
            boolean guest,
            String locale,
            String dateFormatPref,
            boolean emailVerified) {}

    public record PatchSettingsRequest(String locale, String dateFormatPref) {}

    public record ClanOptInRequest(boolean enabled, String surname, String region) {}

    public record ClanOptInResponse(boolean enabled, String surname, String region) {}

    public record ClanMatchHint(Long userId, String region, String message) {}

    public record NotificationResponse(Long id, String type, String payload, String readAt, String createdAt) {}
}
