package com.lineage.service;

import com.lineage.domain.Person;
import com.lineage.domain.Relation;
import com.lineage.repo.PersonRepository;
import com.lineage.repo.RelationRepository;
import com.lineage.web.dto.PersonDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GraphBuilderService {

    private final PersonRepository personRepository;
    private final RelationRepository relationRepository;
    private final TreeAccessService accessService;

    @Transactional(readOnly = true)
    public PersonDtos.GraphResponse fullTree(Long treeId) {
        accessService.requireMembership(treeId);
        List<Person> people = personRepository.findByTreeId(treeId);
        List<Relation> rels = relationRepository.findByTreeId(treeId);
        var nodes =
                people.stream()
                        .map(
                                p ->
                                        new PersonDtos.GraphNode(
                                                p.getId(),
                                                p.getDisplayName(),
                                                p.getNickname() != null ? p.getNickname() : ""))
                        .toList();
        var edges =
                rels.stream()
                        .map(
                                r ->
                                        new PersonDtos.GraphEdge(
                                                "e-" + r.getId(),
                                                r.getRelationType(),
                                                r.getPersonA().getId(),
                                                r.getPersonB().getId()))
                        .toList();
        return new PersonDtos.GraphResponse(nodes, edges);
    }
}
