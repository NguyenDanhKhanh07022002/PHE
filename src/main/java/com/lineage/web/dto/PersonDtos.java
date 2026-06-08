package com.lineage.web.dto;

import jakarta.validation.constraints.NotBlank;import java.time.LocalDate;
import java.util.List;

public final class PersonDtos {

    private PersonDtos() {}

    public record PersonRequest(
            @NotBlank String displayName,
            String nickname,
            LocalDate birthDate,
            LocalDate deathDate,
            String gender,
            String photoUrl,
            String job,
            String address,
            String notes,
            Boolean hideSensitive) {}

    public record PersonResponse(
            Long id,
            Long treeId,
            String displayName,
            String nickname,
            LocalDate birthDate,
            LocalDate deathDate,
            String gender,
            String photoUrl,
            String job,
            String address,
            String notes,
            boolean hideSensitive) {}

    public record RelationRequest(
            com.lineage.domain.RelationType relationType, Long personAId, Long personBId, Integer childOrder) {}

    public record RelationResponse(
            Long id,
            com.lineage.domain.RelationType relationType,
            Long personAId,
            Long personBId,
            Integer childOrder) {}

    public record GraphNode(Long id, String label, String subtitle) {}

    public record GraphEdge(
            String id,
            com.lineage.domain.RelationType relationType,
            Long sourcePersonId,
            Long targetPersonId) {}

    public record GraphResponse(List<GraphNode> nodes, List<GraphEdge> edges) {}

    /**
     * For PARENT_OF: personA is parent, personB is child. Hints pre-fill the form when adding a relative.
     */
    public record RelationSuggestionResponse(
            List<Long> personAIdHints, List<Long> personBIdHints, List<Long> spouseIdHints) {}

    public record RelativesBundle(
            List<Long> parentIds, List<Long> childIds, List<Long> spouseIds, List<Long> siblingIds) {}
}
