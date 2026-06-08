package com.lineage.service;

import com.lineage.config.LineageProperties;
import com.lineage.domain.*;
import com.lineage.mail.MailOutbox;
import com.lineage.repo.*;
import com.lineage.security.JwtService;
import com.lineage.security.TokenHasher;
import com.lineage.web.ApiException;
import com.lineage.web.dto.AuthDtos;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenHasher tokenHasher;
    private final LineageProperties lineageProperties;
    private final MailOutbox mailOutbox;
    private final TreeBootstrapService treeBootstrapService;

    @Transactional
    public AuthDtos.TokenResponse register(AuthDtos.RegisterRequest req) {
        if (userRepository.findByEmailIgnoreCase(req.email()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Email đã được sử dụng");
        }
        var user =
                userRepository.save(
                        User.builder()
                                .email(req.email().trim().toLowerCase())
                                .passwordHash(passwordEncoder.encode(req.password()))
                                .emailVerified(false)
                                .phoneVerified(false)
                                .locale(req.locale())
                                .dateFormatPref(req.dateFormatPref())
                                .guest(false)
                                .build());
        var rawVerify = UUID.randomUUID().toString();
        emailVerificationTokenRepository.save(
                EmailVerificationToken.builder()
                        .user(user)
                        .tokenHash(tokenHasher.sha256(rawVerify))
                        .expiresAt(OffsetDateTime.now().plusDays(7))
                        .build());
        mailOutbox.sendVerification(user.getEmail(), rawVerify);
        treeBootstrapService.ensureDefaultTree(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest req) {
        var user =
                userRepository
                        .findByEmailIgnoreCase(req.email())
                        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sai thông tin"));
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Sai thông tin");
        }
        if (user.getDeletedAt() != null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Tài khoản đã bị xóa");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthDtos.TokenResponse refresh(AuthDtos.RefreshRequest req) {
        var hash = tokenHasher.sha256(req.refreshToken());
        var rt =
                refreshTokenRepository
                        .findByTokenHash(hash)
                        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh"));
        if (rt.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Expired refresh");
        }
        var user = rt.getUser();
        return issueTokens(user);
    }

    @Transactional
    public void logout(AuthDtos.RefreshRequest req) {
        refreshTokenRepository.deleteByTokenHash(tokenHasher.sha256(req.refreshToken()));
    }

    @Transactional
    public void forgotPassword(AuthDtos.ForgotPasswordRequest req) {
        var userOpt = userRepository.findByEmailIgnoreCase(req.email());
        if (userOpt.isEmpty()) {
            return;
        }
        var user = userOpt.get();
        var raw = UUID.randomUUID().toString();
        passwordResetTokenRepository.save(
                PasswordResetToken.builder()
                        .user(user)
                        .tokenHash(tokenHasher.sha256(raw))
                        .expiresAt(OffsetDateTime.now().plusHours(24))
                        .build());
        mailOutbox.sendPasswordReset(user.getEmail(), raw);
    }

    @Transactional
    public void resetPassword(AuthDtos.ResetPasswordRequest req) {
        var hash = tokenHasher.sha256(req.token());
        var prt =
                passwordResetTokenRepository
                        .findByTokenHash(hash)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Token không hợp lệ"));
        if (prt.getUsedAt() != null || prt.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Token hết hạn");
        }
        var user = prt.getUser();
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        prt.setUsedAt(OffsetDateTime.now());
        refreshTokenRepository.deleteByUserId(user.getId());
    }

    @Transactional
    public AuthDtos.TokenResponse guest(AuthDtos.GuestRequest req) {
        if (req.deviceId() == null || req.deviceId().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "deviceId bắt buộc");
        }
        var user =
                userRepository
                        .findByGuestDeviceId(req.deviceId())
                        .orElseGet(
                                () ->
                                        userRepository.save(
                                                User.builder()
                                                        .guestDeviceId(req.deviceId())
                                                        .guest(true)
                                                        .emailVerified(false)
                                                        .phoneVerified(false)
                                                        .build()));
        treeBootstrapService.ensureDefaultTree(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthDtos.TokenResponse oauthGoogle(AuthDtos.OAuthMobileRequest req) {
        if (!lineageProperties.getOauth().isTrustMobileTokens()) {
            throw new ApiException(
                    HttpStatus.NOT_IMPLEMENTED,
                    "Bật lineage.oauth.trust-mobile-tokens hoặc tích hợp verify Google token");
        }
        if (req.providerUserId() == null || req.providerUserId().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "providerUserId bắt buộc");
        }
        var user =
                userRepository
                        .findByGoogleSub(req.providerUserId())
                        .orElseGet(
                                () ->
                                        userRepository.save(
                                                User.builder()
                                                        .googleSub(req.providerUserId())
                                                        .email(
                                                                req.email() != null
                                                                        ? req.email()
                                                                                .trim()
                                                                                .toLowerCase()
                                                                        : null)
                                                        .emailVerified(true)
                                                        .phoneVerified(false)
                                                        .guest(false)
                                                        .build()));
        if (req.email() != null && user.getEmail() == null) {
            user.setEmail(req.email().trim().toLowerCase());
        }
        userRepository.save(user);
        treeBootstrapService.ensureDefaultTree(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthDtos.TokenResponse oauthFacebook(AuthDtos.OAuthMobileRequest req) {
        if (!lineageProperties.getOauth().isTrustMobileTokens()) {
            throw new ApiException(
                    HttpStatus.NOT_IMPLEMENTED,
                    "Bật lineage.oauth.trust-mobile-tokens hoặc tích hợp verify Facebook token");
        }
        if (req.providerUserId() == null || req.providerUserId().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "providerUserId bắt buộc");
        }
        var user =
                userRepository
                        .findByFacebookId(req.providerUserId())
                        .orElseGet(
                                () ->
                                        userRepository.save(
                                                User.builder()
                                                        .facebookId(req.providerUserId())
                                                        .email(
                                                                req.email() != null
                                                                        ? req.email()
                                                                                .trim()
                                                                                .toLowerCase()
                                                                        : null)
                                                        .emailVerified(true)
                                                        .phoneVerified(false)
                                                        .guest(false)
                                                        .build()));
        if (req.email() != null && user.getEmail() == null) {
            user.setEmail(req.email().trim().toLowerCase());
        }
        userRepository.save(user);
        treeBootstrapService.ensureDefaultTree(user);
        return issueTokens(user);
    }

    @Transactional
    public void verifyEmail(AuthDtos.VerifyEmailRequest req) {
        var hash = tokenHasher.sha256(req.token());
        var t =
                emailVerificationTokenRepository
                        .findByTokenHash(hash)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Token không hợp lệ"));
        if (t.getUsedAt() != null || t.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Token hết hạn");
        }
        t.setUsedAt(OffsetDateTime.now());
        t.getUser().setEmailVerified(true);
    }

    private AuthDtos.TokenResponse issueTokens(User user) {
        var access = jwtService.createAccessToken(user.getId());
        var rawRefresh = UUID.randomUUID().toString();
        var days = lineageProperties.getJwt().getRefreshDays();
        refreshTokenRepository.save(
                RefreshToken.builder()
                        .user(user)
                        .tokenHash(tokenHasher.sha256(rawRefresh))
                        .expiresAt(OffsetDateTime.now().plusDays(days))
                        .build());
        return new AuthDtos.TokenResponse(access, rawRefresh);
    }
}
