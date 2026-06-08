package com.lineage.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.*;

@Entity
@Table(name = "life_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LifeEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "tree_id")
    private FamilyTree tree;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id")
    private Person person;

    @Column(nullable = false)
    private String title;

    @Column(name = "event_type", nullable = false, length = 64)
    private String eventType;

    @Column(name = "event_date")
    private LocalDate eventDate;

    @Column(name = "place_text", columnDefinition = "TEXT")
    private String placeText;

    @Column(name = "reminder_at")
    private OffsetDateTime reminderAt;

    @Column(name = "google_calendar_event_id", length = 512)
    private String googleCalendarEventId;

    @Column(name = "reminder_sent_at")
    private OffsetDateTime reminderSentAt;

    @Column(name = "attachment_urls", columnDefinition = "TEXT")
    private String attachmentUrls;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
