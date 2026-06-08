package com.lineage.service;

import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.TreeMembershipRepository;
import com.lineage.web.dto.TreeDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FamilyTreeQueryService {

    private final TreeMembershipRepository membershipRepository;
    private final FamilyTreeRepository familyTreeRepository;
    private final TreeAccessService accessService;

    @Transactional(readOnly = true)
    public List<TreeDtos.TreeSummary> myTrees() {
        var uid = accessService.currentUser().getUser().getId();
        return membershipRepository.findByUserId(uid).stream()
                .map(
                        m ->
                                new TreeDtos.TreeSummary(
                                        m.getTree().getId(),
                                        m.getTree().getName(),
                                        m.getTree().getOwner().getId(),
                                        m.getRole().name()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TreeDtos.TreeSummary get(Long treeId) {
        var m = accessService.requireMembership(treeId);
        var t = m.getTree();
        return new TreeDtos.TreeSummary(t.getId(), t.getName(), t.getOwner().getId(), m.getRole().name());
    }

    @Transactional
    public TreeDtos.TreeSummary rename(Long treeId, TreeDtos.RenameTreeRequest req) {
        accessService.requireAdmin(treeId);
        var m = accessService.requireMembership(treeId);
        var t = m.getTree();
        t.setName(req.name());
        familyTreeRepository.save(t);
        return new TreeDtos.TreeSummary(t.getId(), t.getName(), t.getOwner().getId(), m.getRole().name());
    }
}
