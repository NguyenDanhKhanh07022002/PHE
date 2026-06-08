package com.lineage.web;

import com.lineage.service.GraphBuilderService;
import com.lineage.web.dto.PersonDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trees/{treeId}/graph")
@RequiredArgsConstructor
public class GraphController {

    private final GraphBuilderService graphBuilderService;

    @GetMapping
    PersonDtos.GraphResponse full(@PathVariable Long treeId) {
        return graphBuilderService.fullTree(treeId);
    }
}
