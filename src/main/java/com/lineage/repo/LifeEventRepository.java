package com.lineage.repo;

import com.lineage.domain.LifeEvent;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LifeEventRepository extends JpaRepository<LifeEvent, Long> {

    List<LifeEvent> findByTreeIdOrderByEventDateDesc(Long treeId);

    List<LifeEvent> findByTreeIdAndPersonIdOrderByEventDateDesc(Long treeId, Long personId);

    List<LifeEvent> findByReminderAtNotNullAndReminderSentAtNullAndReminderAtBefore(OffsetDateTime before);
}
