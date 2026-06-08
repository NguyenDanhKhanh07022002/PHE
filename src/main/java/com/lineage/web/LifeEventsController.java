package com.lineage.web;

import com.lineage.service.LifeEventService;
import com.lineage.service.TreeAccessService;
import com.lineage.web.dto.EventDtos;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trees/{treeId}/events")
@RequiredArgsConstructor
public class LifeEventsController {

    private final LifeEventService lifeEventService;
    private final TreeAccessService treeAccessService;

    @GetMapping
    List<EventDtos.LifeEventResponse> listTree(@PathVariable Long treeId) {
        return lifeEventService.listTree(treeId);
    }

    @GetMapping("/person/{personId}")
    List<EventDtos.LifeEventResponse> listPerson(
            @PathVariable Long treeId, @PathVariable Long personId) {
        return lifeEventService.listPerson(treeId, personId);
    }

    @PostMapping
    EventDtos.LifeEventResponse create(
            @PathVariable Long treeId, @Valid @RequestBody EventDtos.LifeEventRequest req) {
        return lifeEventService.create(treeId, req, treeAccessService.currentUser().getUser());
    }

    @PutMapping("/{eventId}")
    EventDtos.LifeEventResponse update(
            @PathVariable Long treeId,
            @PathVariable Long eventId,
            @Valid @RequestBody EventDtos.LifeEventRequest req) {
        return lifeEventService.update(treeId, eventId, req, treeAccessService.currentUser().getUser());
    }

    @DeleteMapping("/{eventId}")
    void delete(@PathVariable Long treeId, @PathVariable Long eventId) {
        lifeEventService.delete(treeId, eventId, treeAccessService.currentUser().getUser());
    }
}
