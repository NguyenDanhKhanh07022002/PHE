package com.lineage.repo;

import com.lineage.domain.TreeMembership;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreeMembershipRepository extends JpaRepository<TreeMembership, Long> {

    Optional<TreeMembership> findByTreeIdAndUserId(Long treeId, Long userId);

    List<TreeMembership> findByTreeId(Long treeId);

    List<TreeMembership> findByUserId(Long userId);
}
