package com.lineage.schedule;

import com.lineage.domain.AppNotification;
import com.lineage.repo.AppNotificationRepository;
import com.lineage.repo.LifeEventRepository;
import com.lineage.repo.TreeMembershipRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {

    private final LifeEventRepository lifeEventRepository;
    private final TreeMembershipRepository membershipRepository;
    private final AppNotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void dispatchDueReminders() {
        var horizon = OffsetDateTime.now().plusMinutes(2);
        var due = lifeEventRepository.findByReminderAtNotNullAndReminderSentAtNullAndReminderAtBefore(horizon);
        for (var e : due) {
            var members = membershipRepository.findByTreeId(e.getTree().getId());
            for (var m : members) {
                try {
                    var payload =
                            objectMapper.writeValueAsString(
                                    Map.of(
                                            "treeId",
                                            e.getTree().getId(),
                                            "eventId",
                                            e.getId(),
                                            "title",
                                            e.getTitle()));
                    notificationRepository.save(
                            AppNotification.builder()
                                    .user(m.getUser())
                                    .type("EVENT_REMINDER")
                                    .payload(payload)
                                    .build());
                } catch (JsonProcessingException ex) {
                    log.warn("reminder payload {}", ex.getMessage());
                }
            }
            e.setReminderSentAt(OffsetDateTime.now());
        }
    }
}
