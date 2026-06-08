package com.lineage.service;

import com.lineage.domain.LifeEvent;
import com.lineage.domain.User;
import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.LifeEventRepository;
import com.lineage.web.ApiException;
import com.lineage.web.dto.EventDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LifeEventService {

    private final LifeEventRepository lifeEventRepository;
    private final TreeAccessService accessService;
    private final FamilyTreeRepository familyTreeRepository;
    private final PersonService personService;
    private final ActivityService activityService;
    private final com.lineage.config.LineageProperties lineageProperties;

    @Transactional(readOnly = true)
    public List<EventDtos.LifeEventResponse> listTree(Long treeId) {
        accessService.requireMembership(treeId);
        return lifeEventRepository.findByTreeIdOrderByEventDateDesc(treeId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventDtos.LifeEventResponse> listPerson(Long treeId, Long personId) {
        accessService.requireMembership(treeId);
        personService.loadPerson(treeId, personId);
        return lifeEventRepository.findByTreeIdAndPersonIdOrderByEventDateDesc(treeId, personId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public EventDtos.LifeEventResponse create(Long treeId, EventDtos.LifeEventRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var person =
                req.personId() != null ? personService.loadPerson(treeId, req.personId()) : null;
        String gcal = req.googleCalendarEventId();
        if (gcal != null && !lineageProperties.getFeatures().isGoogleCalendarSync()) {
            gcal = null;
        }
        var e =
                lifeEventRepository.save(
                        LifeEvent.builder()
                                .tree(tree)
                                .person(person)
                                .title(req.title())
                                .eventType(req.eventType())
                                .eventDate(req.eventDate())
                                .placeText(req.placeText())
                                .reminderAt(req.reminderAt())
                                .googleCalendarEventId(gcal)
                                .attachmentUrls(req.attachmentUrls())
                                .build());
        activityService.log(tree, actor, "EVENT_CREATE", "LifeEvent", e.getId(), e.getTitle());
        return toDto(e);
    }

    @Transactional
    public EventDtos.LifeEventResponse update(Long treeId, Long eventId, EventDtos.LifeEventRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var e = load(treeId, eventId);
        var person =
                req.personId() != null ? personService.loadPerson(treeId, req.personId()) : null;
        e.setPerson(person);
        e.setTitle(req.title());
        e.setEventType(req.eventType());
        e.setEventDate(req.eventDate());
        e.setPlaceText(req.placeText());
        e.setReminderAt(req.reminderAt());
        if (lineageProperties.getFeatures().isGoogleCalendarSync()) {
            e.setGoogleCalendarEventId(req.googleCalendarEventId());
        }
        e.setAttachmentUrls(req.attachmentUrls());
        activityService.log(tree, actor, "EVENT_UPDATE", "LifeEvent", e.getId(), e.getTitle());
        return toDto(lifeEventRepository.save(e));
    }

    @Transactional
    public void delete(Long treeId, Long eventId, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var e = load(treeId, eventId);
        activityService.log(tree, actor, "EVENT_DELETE", "LifeEvent", eventId, e.getTitle());
        lifeEventRepository.delete(e);
    }

    private LifeEvent load(Long treeId, Long eventId) {
        return lifeEventRepository
                .findById(eventId)
                .filter(x -> x.getTree().getId().equals(treeId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    private EventDtos.LifeEventResponse toDto(LifeEvent e) {
        return new EventDtos.LifeEventResponse(
                e.getId(),
                e.getTree().getId(),
                e.getPerson() != null ? e.getPerson().getId() : null,
                e.getTitle(),
                e.getEventType(),
                e.getEventDate(),
                e.getPlaceText(),
                e.getReminderAt(),
                e.getGoogleCalendarEventId(),
                e.getAttachmentUrls());
    }
}
