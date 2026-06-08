package com.lineage.web.dto;

import jakarta.validation.constraints.NotBlank;

public final class TreeDtos {

    private TreeDtos() {}

    public record TreeSummary(Long id, String name, Long ownerId, String myRole) {}

    public record RenameTreeRequest(@NotBlank String name) {}
}
