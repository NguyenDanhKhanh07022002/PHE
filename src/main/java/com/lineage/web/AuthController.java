package com.lineage.web;

import com.lineage.service.AuthService;
import com.lineage.web.dto.AuthDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    AuthDtos.TokenResponse register(@Valid @RequestBody AuthDtos.RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    AuthDtos.TokenResponse login(@Valid @RequestBody AuthDtos.LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/refresh")
    AuthDtos.TokenResponse refresh(@Valid @RequestBody AuthDtos.RefreshRequest req) {
        return authService.refresh(req);
    }

    @PostMapping("/logout")
    void logout(@Valid @RequestBody AuthDtos.RefreshRequest req) {
        authService.logout(req);
    }

    @PostMapping("/forgot-password")
    void forgot(@Valid @RequestBody AuthDtos.ForgotPasswordRequest req) {
        authService.forgotPassword(req);
    }

    @PostMapping("/reset-password")
    void reset(@Valid @RequestBody AuthDtos.ResetPasswordRequest req) {
        authService.resetPassword(req);
    }

    @PostMapping("/guest")
    AuthDtos.TokenResponse guest(@Valid @RequestBody AuthDtos.GuestRequest req) {
        return authService.guest(req);
    }

    @PostMapping("/oauth/google")
    AuthDtos.TokenResponse google(@Valid @RequestBody AuthDtos.OAuthMobileRequest req) {
        return authService.oauthGoogle(req);
    }

    @PostMapping("/oauth/facebook")
    AuthDtos.TokenResponse facebook(@Valid @RequestBody AuthDtos.OAuthMobileRequest req) {
        return authService.oauthFacebook(req);
    }

    @PostMapping("/verify-email")
    void verify(@Valid @RequestBody AuthDtos.VerifyEmailRequest req) {
        authService.verifyEmail(req);
    }
}
