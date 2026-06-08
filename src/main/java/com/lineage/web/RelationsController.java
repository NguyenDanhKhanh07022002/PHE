package com.lineage.web;

import com.lineage.service.RelationEntityService;
import com.lineage.service.TreeAccessService;
import com.lineage.web.dto.PersonDtos;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trees/{treeId}/relations")
@RequiredArgsConstructor
public class RelationsController {

    private final RelationEntityService relationEntityService;
    private final TreeAccessService treeAccessService;

    @GetMapping
    List<PersonDtos.RelationResponse> list(@PathVariable Long treeId) {
        return relationEntityService.list(treeId);
    }

    @PostMapping
    PersonDtos.RelationResponse create(
            @PathVariable Long treeId, @Valid @RequestBody PersonDtos.RelationRequest req) {
        return relationEntityService.create(treeId, req, treeAccessService.currentUser().getUser());
    }

    @DeleteMapping("/{relationId}")
    void delete(@PathVariable Long treeId, @PathVariable Long relationId) {
        relationEntityService.delete(treeId, relationId, treeAccessService.currentUser().getUser());
    }
}
