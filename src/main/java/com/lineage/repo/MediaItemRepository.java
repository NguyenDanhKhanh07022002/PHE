package com.lineage.repo;

import com.lineage.domain.MediaItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MediaItemRepository extends JpaRepository<MediaItem, Long> {

    List<MediaItem> findByTreeIdOrderByYearDescCreatedAtDesc(Long treeId);

    List<MediaItem> findByTreeIdAndYearOrderByCreatedAtDesc(Long treeId, Integer year);

    @Query(
            "SELECT DISTINCT m FROM MediaItem m JOIN m.taggedPeople p WHERE m.tree.id = :treeId AND p.id = :personId ORDER BY m.year DESC, m.createdAt DESC")
    List<MediaItem> findByTreeIdAndTaggedPerson(@Param("treeId") Long treeId, @Param("personId") Long personId);
}
