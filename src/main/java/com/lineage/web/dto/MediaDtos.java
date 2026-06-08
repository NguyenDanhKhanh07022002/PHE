package com.lineage.web.dto;

import com.lineage.domain.MediaSource;
import java.util.List;

public final class MediaDtos {

    private MediaDtos() {}

    public record MediaItemResponse(
            Long id,
            Long treeId,
            Integer year,
            String publicUrl,
            MediaSource source,
            List<Long> taggedPersonIds) {}

    public record MediaTagRequest(List<Long> personIds) {}
}
