package com.lineage.service;

import com.lineage.domain.ActivityLog;
import com.lineage.domain.AppNotification;
import com.lineage.domain.FamilyTree;
import com.lineage.domain.User;
import com.lineage.repo.ActivityLogRepository;
import com.lineage.repo.AppNotificationRepository;
import com.lineage.repo.TreeMembershipRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityLogRepository activityLogRepository;
    private final AppNotificationRepository notificationRepository;
    private final TreeMembershipRepository membershipRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void log(
            FamilyTree tree,
            User actor,
            String action,
            String entityType,
            Long entityId,
            String summary) {
        activityLogRepository.save(
                ActivityLog.builder()
                        .tree(tree)
                        .actor(actor)
                        .action(action)
                        .entityType(entityType)
                        .entityId(entityId)
                        .summary(summary)
                        .build());
        var members = membershipRepository.findByTreeId(tree.getId());
        for (var m : members) {
            if (actor != null && m.getUser().getId().equals(actor.getId())) {
                continue;
            }
            try {
                var payload =
                        objectMapper.writeValueAsString(
                                Map.of(
                                        "treeId",
                                        tree.getId(),
                                        "action",
                                        action,
                                        "summary",
                                        summary != null ? summary : ""));
                notificationRepository.save(
                        AppNotification.builder()
                                .user(m.getUser())
                                .type("TREE_ACTIVITY")
                                .payload(payload)
                                .build());
            } catch (JsonProcessingException ignored) {
                // skip notification if serialization fails
            }
        }
    }
}
