package com.lineage.web;

import com.lineage.service.PersonService;
import com.lineage.service.PdfExportService;
import com.lineage.service.RelativesService;
import com.lineage.service.TreeAccessService;
import com.lineage.web.dto.PersonDtos;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trees/{treeId}/persons")
@RequiredArgsConstructor
public class PersonsController {

    private final PersonService personService;
    private final RelativesService relativesService;
    private final PdfExportService pdfExportService;
    private final TreeAccessService treeAccessService;

    @GetMapping
    List<PersonDtos.PersonResponse> list(@PathVariable Long treeId, @RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            return personService.search(treeId, q);
        }
        return personService.list(treeId);
    }

    @GetMapping("/{personId}")
    PersonDtos.PersonResponse get(@PathVariable Long treeId, @PathVariable Long personId) {
        return personService.get(treeId, personId);
    }

    @GetMapping("/{personId}/relatives")
    PersonDtos.RelativesBundle relatives(@PathVariable Long treeId, @PathVariable Long personId) {
        return relativesService.relatives(treeId, personId);
    }

    @GetMapping("/suggestions/relations")
    PersonDtos.RelationSuggestionResponse suggest(
            @PathVariable Long treeId,
            @RequestParam Long anchorPersonId,
            @RequestParam String intent) {
        return relativesService.suggest(treeId, anchorPersonId, intent);
    }

    @PostMapping
    PersonDtos.PersonResponse create(@PathVariable Long treeId, @Valid @RequestBody PersonDtos.PersonRequest req) {
        return personService.create(treeId, req, treeAccessService.currentUser().getUser());
    }

    @PutMapping("/{personId}")
    PersonDtos.PersonResponse update(
            @PathVariable Long treeId,
            @PathVariable Long personId,
            @Valid @RequestBody PersonDtos.PersonRequest req) {
        return personService.update(treeId, personId, req, treeAccessService.currentUser().getUser());
    }

    @DeleteMapping("/{personId}")
    void delete(@PathVariable Long treeId, @PathVariable Long personId) {
        personService.delete(treeId, personId, treeAccessService.currentUser().getUser());
    }

    @GetMapping("/{personId}/export.pdf")
    ResponseEntity<byte[]> pdf(@PathVariable Long treeId, @PathVariable Long personId) {
        byte[] bytes = pdfExportService.exportPersonPdf(treeId, personId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=person-" + personId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }
}
