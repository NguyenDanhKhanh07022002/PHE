package com.lineage.service;

import com.lineage.domain.Invite;
import com.lineage.domain.TreeMembership;
import com.lineage.domain.User;
import com.lineage.mail.MailOutbox;
import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.InviteRepository;
import com.lineage.repo.TreeMembershipRepository;
import com.lineage.security.TokenHasher;
import com.lineage.web.ApiException;
import com.lineage.web.dto.InviteDtos;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InviteService {

    private final InviteRepository inviteRepository;
    private final TreeMembershipRepository membershipRepository;
    private final FamilyTreeRepository familyTreeRepository;
    private final TreeAccessService accessService;
    private final TokenHasher tokenHasher;
    private final MailOutbox mailOutbox;
    private final com.lineage.config.LineageProperties lineageProperties;

    @Transactional
    public InviteDtos.CreateInviteResponse create(Long treeId, InviteDtos.CreateInviteRequest req, User actor) {
        accessService.requireAdmin(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var raw = UUID.randomUUID().toString();
        inviteRepository.save(
                Invite.builder()
                        .tree(tree)
                        .tokenHash(tokenHasher.sha256(raw))
                        .email(req.email().trim().toLowerCase())
                        .role(req.role())
                        .expiresAt(OffsetDateTime.now().plusDays(14))
                        .createdBy(actor)
                        .build());
        mailOutbox.sendInvite(req.email(), raw);
        var link = lineageProperties.getApp().getBaseUrl() + "/invite?token=" + raw;
        return new InviteDtos.CreateInviteResponse(raw, link);
    }

    @Transactional
    public void accept(InviteDtos.AcceptInviteRequest req, User user) {
        if (user.getEmail() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cần email trên tài khoản để nhận lời mời");
        }
        var inv =
                inviteRepository
                        .findByTokenHash(tokenHasher.sha256(req.token()))
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Token không hợp lệ"));
        if (inv.getAcceptedAt() != null || inv.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Lời mời hết hạn hoặc đã dùng");
        }
        if (!inv.getEmail().equalsIgnoreCase(user.getEmail().trim())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Email không khớp lời mời");
        }
        if (membershipRepository.findByTreeIdAndUserId(inv.getTree().getId(), user.getId()).isPresent()) {
            inv.setAcceptedAt(OffsetDateTime.now());
            return;
        }
        membershipRepository.save(
                TreeMembership.builder()
                        .tree(inv.getTree())
                        .user(user)
                        .role(inv.getRole())
                        .invitedBy(inv.getCreatedBy())
                        .build());
        inv.setAcceptedAt(OffsetDateTime.now());
    }
}
