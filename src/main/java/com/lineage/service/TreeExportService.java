package com.lineage.service;

import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.PersonRepository;
import com.lineage.repo.RelationRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TreeExportService {

    private final TreeAccessService accessService;
    private final FamilyTreeRepository familyTreeRepository;
    private final PersonRepository personRepository;
    private final RelationRepository relationRepository;
    private final PersonService personService;
    private final GraphBuilderService graphBuilderService;
    private final LifeEventService lifeEventService;
    private final MediaItemService mediaItemService;
    private final PlaceService placeService;

    @Transactional(readOnly = true)
    public Map<String, Object> exportJson(Long treeId) {
        accessService.requireMembership(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow();
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("version", 1);
        root.put(
                "tree",
                Map.of(
                        "id",
                        tree.getId(),
                        "name",
                        tree.getName(),
                        "ownerId",
                        tree.getOwner().getId()));
        root.put(
                "people",
                personRepository.findByTreeId(treeId).stream().map(personService::toPublicDto).toList());
        root.put("relations", relationRepository.findByTreeId(treeId).stream().map(this::relationMap).toList());
        root.put("events", lifeEventService.listTree(treeId));
        root.put("media", mediaItemService.list(treeId, null, null));
        root.put("places", placeService.list(treeId));
        root.put("graph", graphBuilderService.fullTree(treeId));
        return root;
    }

    private Map<String, Object> relationMap(com.lineage.domain.Relation r) {
        return Map.of(
                "id",
                r.getId(),
                "type",
                r.getRelationType().name(),
                "personAId",
                r.getPersonA().getId(),
                "personBId",
                r.getPersonB().getId(),
                "childOrder",
                r.getChildOrder() != null ? r.getChildOrder() : 0);
    }
}
