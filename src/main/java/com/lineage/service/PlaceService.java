package com.lineage.service;

import com.lineage.domain.Place;
import com.lineage.domain.User;
import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.PlaceRepository;
import com.lineage.web.ApiException;
import com.lineage.web.dto.PlaceDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final TreeAccessService accessService;
    private final FamilyTreeRepository familyTreeRepository;
    private final PersonService personService;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public List<PlaceDtos.PlaceResponse> list(Long treeId) {
        accessService.requireMembership(treeId);
        return placeRepository.findByTreeIdOrderByOrderIndexAsc(treeId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PlaceDtos.PlaceResponse> migrationPath(Long treeId, String groupId) {
        accessService.requireMembership(treeId);
        return placeRepository.findByTreeIdAndMigrationGroupIdOrderByOrderIndexAsc(treeId, groupId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public PlaceDtos.PlaceResponse create(Long treeId, PlaceDtos.PlaceRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var person =
                req.personId() != null ? personService.loadPerson(treeId, req.personId()) : null;
        var p =
                placeRepository.save(
                        Place.builder()
                                .tree(tree)
                                .person(person)
                                .label(req.label())
                                .lat(req.lat())
                                .lng(req.lng())
                                .orderIndex(req.orderIndex())
                                .migrationGroupId(req.migrationGroupId())
                                .build());
        activityService.log(tree, actor, "PLACE_CREATE", "Place", p.getId(), p.getLabel());
        return toDto(p);
    }

    @Transactional
    public PlaceDtos.PlaceResponse update(Long treeId, Long placeId, PlaceDtos.PlaceRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var p = load(treeId, placeId);
        var person =
                req.personId() != null ? personService.loadPerson(treeId, req.personId()) : null;
        p.setPerson(person);
        p.setLabel(req.label());
        p.setLat(req.lat());
        p.setLng(req.lng());
        p.setOrderIndex(req.orderIndex());
        p.setMigrationGroupId(req.migrationGroupId());
        activityService.log(tree, actor, "PLACE_UPDATE", "Place", p.getId(), p.getLabel());
        return toDto(placeRepository.save(p));
    }

    @Transactional
    public void delete(Long treeId, Long placeId, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var p = load(treeId, placeId);
        activityService.log(tree, actor, "PLACE_DELETE", "Place", placeId, p.getLabel());
        placeRepository.delete(p);
    }

    private Place load(Long treeId, Long placeId) {
        return placeRepository
                .findById(placeId)
                .filter(x -> x.getTree().getId().equals(treeId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Place not found"));
    }

    private PlaceDtos.PlaceResponse toDto(Place p) {
        return new PlaceDtos.PlaceResponse(
                p.getId(),
                p.getTree().getId(),
                p.getPerson() != null ? p.getPerson().getId() : null,
                p.getLabel(),
                p.getLat(),
                p.getLng(),
                p.getOrderIndex(),
                p.getMigrationGroupId());
    }
}
