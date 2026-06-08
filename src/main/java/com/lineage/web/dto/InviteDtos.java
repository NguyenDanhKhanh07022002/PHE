package com.lineage.web.dto;

import com.lineage.domain.TreeRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class InviteDtos {

    private InviteDtos() {}

    public record CreateInviteRequest(@Email @NotBlank String email, @NotNull TreeRole role) {}

    public record CreateInviteResponse(String rawToken, String inviteLink) {}

    public record AcceptInviteRequest(@NotBlank String token) {}
}
