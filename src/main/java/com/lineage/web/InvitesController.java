package com.lineage.web;

import com.lineage.service.InviteService;
import com.lineage.service.TreeAccessService;
import com.lineage.web.dto.InviteDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class InvitesController {

    private final InviteService inviteService;
    private final TreeAccessService treeAccessService;

    @PostMapping("/api/trees/{treeId}/invites")
    InviteDtos.CreateInviteResponse create(
            @PathVariable Long treeId, @Valid @RequestBody InviteDtos.CreateInviteRequest req) {
        return inviteService.create(treeId, req, treeAccessService.currentUser().getUser());
    }

    @PostMapping("/api/invites/accept")
    void accept(@Valid @RequestBody InviteDtos.AcceptInviteRequest req) {
        inviteService.accept(req, treeAccessService.currentUser().getUser());
    }
}
