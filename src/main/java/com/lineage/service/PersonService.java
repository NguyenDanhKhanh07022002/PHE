package com.lineage.service;

import com.lineage.domain.Person;
import com.lineage.domain.User;
import com.lineage.repo.PersonRepository;
import com.lineage.web.ApiException;
import com.lineage.web.dto.PersonDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final TreeAccessService accessService;
    private final com.lineage.repo.FamilyTreeRepository familyTreeRepository;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public List<PersonDtos.PersonResponse> list(Long treeId) {
        accessService.requireMembership(treeId);
        return personRepository.findByTreeId(treeId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PersonDtos.PersonResponse> search(Long treeId, String q) {
        accessService.requireMembership(treeId);
        if (q == null || q.isBlank()) {
            return list(treeId);
        }
        return personRepository.findByTreeIdAndDisplayNameContainingIgnoreCase(treeId, q).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PersonDtos.PersonResponse get(Long treeId, Long personId) {
        accessService.requireMembership(treeId);
        var p = loadPerson(treeId, personId);
        return toDto(p);
    }

    @Transactional
    public PersonDtos.PersonResponse create(Long treeId, PersonDtos.PersonRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var p =
                personRepository.save(
                        Person.builder()
                                .tree(tree)
                                .displayName(req.displayName())
                                .nickname(req.nickname())
                                .birthDate(req.birthDate())
                                .deathDate(req.deathDate())
                                .gender(req.gender())
                                .photoUrl(req.photoUrl())
                                .job(req.job())
                                .address(req.address())
                                .notes(req.notes())
                                .hideSensitive(Boolean.TRUE.equals(req.hideSensitive()))
                                .build());
        activityService.log(tree, actor, "PERSON_CREATE", "Person", p.getId(), p.getDisplayName());
        return toDto(p);
    }

    @Transactional
    public PersonDtos.PersonResponse update(Long treeId, Long personId, PersonDtos.PersonRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var p = loadPerson(treeId, personId);
        p.setDisplayName(req.displayName());
        p.setNickname(req.nickname());
        p.setBirthDate(req.birthDate());
        p.setDeathDate(req.deathDate());
        p.setGender(req.gender());
        p.setPhotoUrl(req.photoUrl());
        p.setJob(req.job());
        p.setAddress(req.address());
        p.setNotes(req.notes());
        if (req.hideSensitive() != null) {
            p.setHideSensitive(req.hideSensitive());
        }
        activityService.log(tree, actor, "PERSON_UPDATE", "Person", p.getId(), p.getDisplayName());
        return toDto(personRepository.save(p));
    }

    @Transactional
    public void delete(Long treeId, Long personId, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var p = loadPerson(treeId, personId);
        activityService.log(tree, actor, "PERSON_DELETE", "Person", personId, p.getDisplayName());
        personRepository.delete(p);
    }

    public Person loadPerson(Long treeId, Long personId) {
        return personRepository
                .findById(personId)
                .filter(pp -> pp.getTree().getId().equals(treeId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Person not found"));
    }

    public PersonDtos.PersonResponse toPublicDto(Person p) {
        return toDto(p);
    }

    private PersonDtos.PersonResponse toDto(Person p) {
        return new PersonDtos.PersonResponse(
                p.getId(),
                p.getTree().getId(),
                p.getDisplayName(),
                p.getNickname(),
                p.getBirthDate(),
                p.getDeathDate(),
                p.getGender(),
                p.getPhotoUrl(),
                p.getJob(),
                p.getAddress(),
                p.getNotes(),
                p.isHideSensitive());
    }
}
