package com.lineage.service;

import com.lineage.domain.RelationType;
import com.lineage.repo.RelationRepository;
import com.lineage.web.dto.PersonDtos;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RelativesService {

    private final RelationRepository relationRepository;
    private final TreeAccessService accessService;
    private final PersonService personService;

    @Transactional(readOnly = true)
    public PersonDtos.RelativesBundle relatives(Long treeId, Long personId) {
        accessService.requireMembership(treeId);
        personService.loadPerson(treeId, personId);
        var rels = relationRepository.findByTreeId(treeId);
        Set<Long> parents = new LinkedHashSet<>();
        Set<Long> children = new LinkedHashSet<>();
        Set<Long> spouses = new LinkedHashSet<>();
        Set<Long> siblings = new LinkedHashSet<>();
        for (var r : rels) {
            if (r.getRelationType() == RelationType.PARENT_OF) {
                if (r.getPersonB().getId().equals(personId)) {
                    parents.add(r.getPersonA().getId());
                }
                if (r.getPersonA().getId().equals(personId)) {
                    children.add(r.getPersonB().getId());
                }
            } else if (r.getRelationType() == RelationType.SPOUSE_OF) {
                if (r.getPersonA().getId().equals(personId)) {
                    spouses.add(r.getPersonB().getId());
                }
                if (r.getPersonB().getId().equals(personId)) {
                    spouses.add(r.getPersonA().getId());
                }
            } else if (r.getRelationType() == RelationType.SIBLING_OF) {
                if (r.getPersonA().getId().equals(personId)) {
                    siblings.add(r.getPersonB().getId());
                }
                if (r.getPersonB().getId().equals(personId)) {
                    siblings.add(r.getPersonA().getId());
                }
            }
        }
        return new PersonDtos.RelativesBundle(
                new ArrayList<>(parents),
                new ArrayList<>(children),
                new ArrayList<>(spouses),
                new ArrayList<>(siblings));
    }

    @Transactional(readOnly = true)
    public PersonDtos.RelationSuggestionResponse suggest(Long treeId, Long anchorPersonId, String intent) {
        accessService.requireMembership(treeId);
        personService.loadPerson(treeId, anchorPersonId);
        if ("ADD_CHILD".equalsIgnoreCase(intent)) {
            return new PersonDtos.RelationSuggestionResponse(
                    List.of(anchorPersonId), List.of(), List.of());
        }
        if ("ADD_PARENT".equalsIgnoreCase(intent)) {
            return new PersonDtos.RelationSuggestionResponse(
                    List.of(), List.of(anchorPersonId), List.of());
        }
        if ("ADD_SPOUSE".equalsIgnoreCase(intent)) {
            return new PersonDtos.RelationSuggestionResponse(
                    List.of(), List.of(), List.of(anchorPersonId));
        }
        return new PersonDtos.RelationSuggestionResponse(List.of(), List.of(), List.of());
    }
}
