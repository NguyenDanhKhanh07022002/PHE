package com.lineage.service;

import com.lineage.domain.ClanMatchOptIn;
import com.lineage.domain.User;
import com.lineage.repo.ClanMatchOptInRepository;
import com.lineage.repo.RefreshTokenRepository;
import com.lineage.repo.UserRepository;
import com.lineage.web.ApiException;
import com.lineage.web.dto.UserDtos;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserAccountService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ClanMatchOptInRepository clanMatchOptInRepository;
    private final TreeAccessService accessService;
    private final ClanMatchingService clanMatchingService;

    public UserDtos.MeResponse me() {
        var u = accessService.currentUser().getUser();
        return new UserDtos.MeResponse(
                u.getId(),
                u.getEmail(),
                u.isGuest(),
                u.getLocale(),
                u.getDateFormatPref(),
                u.isEmailVerified());
    }

    @Transactional
    public UserDtos.MeResponse patchSettings(UserDtos.PatchSettingsRequest req) {
        var u = accessService.currentUser().getUser();
        if (req.locale() != null) {
            u.setLocale(req.locale());
        }
        if (req.dateFormatPref() != null) {
            u.setDateFormatPref(req.dateFormatPref());
        }
        userRepository.save(u);
        return me();
    }

    @Transactional
    public void deleteAccount() {
        var u = accessService.currentUser().getUser();
        u.setDeletedAt(Instant.now());
        u.setEmail("deleted-" + u.getId() + "@invalid.local");
        userRepository.save(u);
        refreshTokenRepository.deleteByUserId(u.getId());
    }

    @Transactional
    public UserDtos.ClanOptInResponse clanOptIn(UserDtos.ClanOptInRequest req) {
        var u = accessService.currentUser().getUser();
        var row =
                clanMatchOptInRepository
                        .findById(u.getId())
                        .orElseGet(
                                () ->
                                        ClanMatchOptIn.builder()
                                                .user(u)
                                                .enabled(false)
                                                .build());
        row.setEnabled(req.enabled());
        row.setSurname(req.surname());
        row.setRegion(req.region());
        row.setUpdatedAt(OffsetDateTime.now());
        clanMatchOptInRepository.save(row);
        return new UserDtos.ClanOptInResponse(
                row.isEnabled(), row.getSurname(), row.getRegion());
    }

    @Transactional(readOnly = true)
    public UserDtos.ClanOptInResponse getClanOptIn() {
        var u = accessService.currentUser().getUser();
        return clanMatchOptInRepository
                .findById(u.getId())
                .map(
                        row ->
                                new UserDtos.ClanOptInResponse(
                                        row.isEnabled(), row.getSurname(), row.getRegion()))
                .orElse(new UserDtos.ClanOptInResponse(false, null, null));
    }

    @Transactional(readOnly = true)
    public List<UserDtos.ClanMatchHint> clanMatches() {
        return clanMatchingService.matchesForCurrentUser();
    }
}
