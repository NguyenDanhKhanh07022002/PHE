package com.lineage.repo;

import com.lineage.domain.Relation;
import com.lineage.domain.RelationType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RelationRepository extends JpaRepository<Relation, Long> {

    List<Relation> findByTreeId(Long treeId);

    List<Relation> findByTreeIdAndRelationType(Long treeId, RelationType type);

    void deleteByTreeId(Long treeId);
}
