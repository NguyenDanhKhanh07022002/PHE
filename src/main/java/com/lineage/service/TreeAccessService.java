package com.lineage.service;

import com.lineage.domain.TreeMembership;
import com.lineage.domain.TreeRole;
import com.lineage.repo.TreeMembershipRepository;
import com.lineage.security.UserPrincipal;
import com.lineage.web.ApiException;
import java.util.EnumSet;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TreeAccessService {

    private static final EnumSet<TreeRole> EDIT_ROLES =
            EnumSet.of(TreeRole.OWNER, TreeRole.ADMIN, TreeRole.EDITOR);

    private final TreeMembershipRepository membershipRepository;

    public UserPrincipal currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal up)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return up;
    }

    public TreeMembership requireMembership(Long treeId) {
        var uid = currentUser().getUser().getId();
        return membershipRepository
                .findByTreeIdAndUserId(treeId, uid)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "No access to tree"));
    }

    public void requireCanEdit(Long treeId) {
        var m = requireMembership(treeId);
        if (!EDIT_ROLES.contains(m.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Read-only");
        }
    }

    public void requireAdmin(Long treeId) {
        var m = requireMembership(treeId);
        if (m.getRole() != TreeRole.OWNER && m.getRole() != TreeRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin only");
        }
    }
}
