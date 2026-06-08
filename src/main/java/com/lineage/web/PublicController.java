package com.lineage.web;

import com.lineage.service.AuthService;
import com.lineage.web.dto.AuthDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final AuthService authService;

    @GetMapping("/verify-email")
    String verifyEmail(@RequestParam String token) {
        authService.verifyEmail(new AuthDtos.VerifyEmailRequest(token));
        return "Email verified";
    }
}
