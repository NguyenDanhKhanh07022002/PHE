package com.lineage.service;

import com.lineage.domain.*;
import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.TreeMembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TreeBootstrapService {

    private final FamilyTreeRepository familyTreeRepository;
    private final TreeMembershipRepository membershipRepository;

    @Transactional
    public FamilyTree ensureDefaultTree(User user) {
        var existing = membershipRepository.findByUserId(user.getId());
        if (!existing.isEmpty()) {
            return existing.getFirst().getTree();
        }
        var tree =
                familyTreeRepository.save(
                        FamilyTree.builder().owner(user).name("Gia phả của tôi").build());
        membershipRepository.save(
                TreeMembership.builder()
                        .tree(tree)
                        .user(user)
                        .role(TreeRole.OWNER)
                        .invitedBy(null)
                        .build());
        return tree;
    }
}
