package com.lineage.web;

import com.lineage.service.PlaceService;
import com.lineage.service.TreeAccessService;
import com.lineage.web.dto.PlaceDtos;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trees/{treeId}/places")
@RequiredArgsConstructor
public class PlacesController {

    private final PlaceService placeService;
    private final TreeAccessService treeAccessService;

    @GetMapping
    List<PlaceDtos.PlaceResponse> list(@PathVariable Long treeId) {
        return placeService.list(treeId);
    }

    @GetMapping("/migration/{groupId}")
    List<PlaceDtos.PlaceResponse> migration(
            @PathVariable Long treeId, @PathVariable String groupId) {
        return placeService.migrationPath(treeId, groupId);
    }

    @PostMapping
    PlaceDtos.PlaceResponse create(
            @PathVariable Long treeId, @Valid @RequestBody PlaceDtos.PlaceRequest req) {
        return placeService.create(treeId, req, treeAccessService.currentUser().getUser());
    }

    @PutMapping("/{placeId}")
    PlaceDtos.PlaceResponse update(
            @PathVariable Long treeId,
            @PathVariable Long placeId,
            @Valid @RequestBody PlaceDtos.PlaceRequest req) {
        return placeService.update(treeId, placeId, req, treeAccessService.currentUser().getUser());
    }

    @DeleteMapping("/{placeId}")
    void delete(@PathVariable Long treeId, @PathVariable Long placeId) {
        placeService.delete(treeId, placeId, treeAccessService.currentUser().getUser());
    }
}
