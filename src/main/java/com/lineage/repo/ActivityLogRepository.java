package com.lineage.repo;

import com.lineage.domain.ActivityLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByTreeIdOrderByCreatedAtDesc(Long treeId);
}
