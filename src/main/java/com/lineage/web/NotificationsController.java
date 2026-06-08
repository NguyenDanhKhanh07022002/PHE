package com.lineage.web;

import com.lineage.service.NotificationQueryService;
import com.lineage.web.dto.UserDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationsController {

    private final NotificationQueryService notificationQueryService;

    @GetMapping
    List<UserDtos.NotificationResponse> list() {
        return notificationQueryService.myNotifications();
    }

    @PostMapping("/{id}/read")
    void read(@PathVariable Long id) {
        notificationQueryService.markRead(id);
    }
}
