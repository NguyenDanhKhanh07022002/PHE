package com.lineage.web.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class EventDtos {

    private EventDtos() {}

    public record LifeEventRequest(
            Long personId,
            @NotBlank String title,
            @NotBlank String eventType,
            LocalDate eventDate,
            String placeText,
            OffsetDateTime reminderAt,
            String attachmentUrls,
            String googleCalendarEventId) {}

    public record LifeEventResponse(
            Long id,
            Long treeId,
            Long personId,
            String title,
            String eventType,
            LocalDate eventDate,
            String placeText,
            OffsetDateTime reminderAt,
            String googleCalendarEventId,
            String attachmentUrls) {}
}
