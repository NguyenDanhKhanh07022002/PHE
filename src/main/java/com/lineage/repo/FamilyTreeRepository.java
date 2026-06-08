package com.lineage.repo;

import com.lineage.domain.FamilyTree;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FamilyTreeRepository extends JpaRepository<FamilyTree, Long> {

    List<FamilyTree> findByOwnerId(Long ownerId);
}
