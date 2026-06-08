package com.lineage.web;

import com.lineage.service.UserAccountService;
import com.lineage.web.dto.UserDtos;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserAccountService userAccountService;

    @GetMapping
    UserDtos.MeResponse me() {
        return userAccountService.me();
    }

    @PatchMapping("/settings")
    UserDtos.MeResponse settings(@Valid @RequestBody UserDtos.PatchSettingsRequest req) {
        return userAccountService.patchSettings(req);
    }

    @DeleteMapping
    void delete() {
        userAccountService.deleteAccount();
    }

    @GetMapping("/clan-opt-in")
    UserDtos.ClanOptInResponse getClan() {
        return userAccountService.getClanOptIn();
    }

    @PutMapping("/clan-opt-in")
    UserDtos.ClanOptInResponse putClan(@Valid @RequestBody UserDtos.ClanOptInRequest req) {
        return userAccountService.clanOptIn(req);
    }

    @GetMapping("/clan-matches")
    List<UserDtos.ClanMatchHint> clanMatches() {
        return userAccountService.clanMatches();
    }
}
