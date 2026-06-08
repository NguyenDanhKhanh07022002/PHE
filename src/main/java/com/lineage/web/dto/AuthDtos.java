package com.lineage.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8) String password,
            String locale,
            String dateFormatPref) {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record ForgotPasswordRequest(@Email @NotBlank String email) {}

    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min = 8) String newPassword) {}

    public record GuestRequest(@NotBlank String deviceId) {}

    public record OAuthMobileRequest(String providerUserId, @Email String email) {}

    public record VerifyEmailRequest(@NotBlank String token) {}

    public record TokenResponse(String accessToken, String refreshToken) {}
}
