package com.lineage.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class PlaceDtos {

    private PlaceDtos() {}

    public record PlaceRequest(
            Long personId,
            @NotBlank String label,
            @NotNull Double lat,
            @NotNull Double lng,
            int orderIndex,
            String migrationGroupId) {}

    public record PlaceResponse(
            Long id,
            Long treeId,
            Long personId,
            String label,
            double lat,
            double lng,
            int orderIndex,
            String migrationGroupId) {}
}
