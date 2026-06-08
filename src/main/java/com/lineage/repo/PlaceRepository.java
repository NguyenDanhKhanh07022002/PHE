package com.lineage.repo;

import com.lineage.domain.Place;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    List<Place> findByTreeIdOrderByOrderIndexAsc(Long treeId);

    List<Place> findByTreeIdAndMigrationGroupIdOrderByOrderIndexAsc(Long treeId, String migrationGroupId);
}
