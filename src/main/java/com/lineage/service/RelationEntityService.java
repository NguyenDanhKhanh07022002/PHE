package com.lineage.service;

import com.lineage.domain.Relation;
import com.lineage.domain.RelationType;
import com.lineage.domain.User;
import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.RelationRepository;
import com.lineage.web.ApiException;
import com.lineage.web.dto.PersonDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RelationEntityService {

    private final RelationRepository relationRepository;
    private final PersonService personService;
    private final TreeAccessService accessService;
    private final RelationGraphService graphService;
    private final FamilyTreeRepository familyTreeRepository;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public List<PersonDtos.RelationResponse> list(Long treeId) {
        accessService.requireMembership(treeId);
        return relationRepository.findByTreeId(treeId).stream().map(this::toDto).toList();
    }

    @Transactional
    public PersonDtos.RelationResponse create(Long treeId, PersonDtos.RelationRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var a = personService.loadPerson(treeId, req.personAId());
        var b = personService.loadPerson(treeId, req.personBId());
        if (req.relationType() == RelationType.PARENT_OF) {
            graphService.assertNoParentCycle(treeId, a.getId(), b.getId());
        }
        var r =
                relationRepository.save(
                        Relation.builder()
                                .tree(tree)
                                .relationType(req.relationType())
                                .personA(a)
                                .personB(b)
                                .childOrder(req.childOrder())
                                .build());
        activityService.log(tree, actor, "RELATION_CREATE", "Relation", r.getId(), req.relationType().name());
        return toDto(r);
    }

    @Transactional
    public void delete(Long treeId, Long relationId, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var r =
                relationRepository
                        .findById(relationId)
                        .filter(x -> x.getTree().getId().equals(treeId))
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Relation not found"));
        activityService.log(tree, actor, "RELATION_DELETE", "Relation", relationId, null);
        relationRepository.delete(r);
    }

    private PersonDtos.RelationResponse toDto(Relation r) {
        return new PersonDtos.RelationResponse(
                r.getId(),
                r.getRelationType(),
                r.getPersonA().getId(),
                r.getPersonB().getId(),
                r.getChildOrder());
    }
}
