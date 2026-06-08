package com.lineage.service;

import com.lineage.repo.AppNotificationRepository;
import com.lineage.web.ApiException;
import com.lineage.web.dto.UserDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationQueryService {

    private final AppNotificationRepository notificationRepository;
    private final TreeAccessService accessService;

    @Transactional(readOnly = true)
    public List<UserDtos.NotificationResponse> myNotifications() {
        var uid = accessService.currentUser().getUser().getId();
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(uid).stream()
                .map(
                        n ->
                                new UserDtos.NotificationResponse(
                                        n.getId(),
                                        n.getType(),
                                        n.getPayload(),
                                        n.getReadAt() != null ? n.getReadAt().toString() : null,
                                        n.getCreatedAt().toString()))
                .toList();
    }

    @Transactional
    public void markRead(Long id) {
        var uid = accessService.currentUser().getUser().getId();
        var n =
                notificationRepository
                        .findById(id)
                        .filter(x -> x.getUser().getId().equals(uid))
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Notification not found"));
        if (n.getReadAt() == null) {
            n.setReadAt(java.time.OffsetDateTime.now());
        }
    }
}
