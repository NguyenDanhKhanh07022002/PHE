package com.lineage.web;

import com.lineage.service.FamilyTreeQueryService;
import com.lineage.service.TreeAccessService;
import com.lineage.service.TreeExportService;
import com.lineage.web.dto.TreeDtos;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trees")
@RequiredArgsConstructor
public class TreesController {

    private final FamilyTreeQueryService familyTreeQueryService;
    private final TreeExportService treeExportService;
    private final TreeAccessService treeAccessService;
    private final com.lineage.repo.TreeMembershipRepository membershipRepository;
    private final ObjectMapper objectMapper;

    @GetMapping
    List<TreeDtos.TreeSummary> mine() {
        return familyTreeQueryService.myTrees();
    }

    @GetMapping("/{treeId}")
    TreeDtos.TreeSummary one(@PathVariable Long treeId) {
        return familyTreeQueryService.get(treeId);
    }

    @PatchMapping("/{treeId}")
    TreeDtos.TreeSummary rename(
            @PathVariable Long treeId, @Valid @RequestBody TreeDtos.RenameTreeRequest req) {
        return familyTreeQueryService.rename(treeId, req);
    }

    @GetMapping("/{treeId}/export")
    ResponseEntity<byte[]> export(@PathVariable Long treeId) throws Exception {
        Map<String, Object> data = treeExportService.exportJson(treeId);
        byte[] json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(data);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tree-" + treeId + ".json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    @GetMapping("/{treeId}/members")
    List<Map<String, Object>> members(@PathVariable Long treeId) {
        treeAccessService.requireMembership(treeId);
        return membershipRepository.findByTreeId(treeId).stream()
                .map(
                        m -> {
                            var u = m.getUser();
                            var email = u.getEmail();
                            var masked = email == null ? null : maskEmail(email);
                            return Map.<String, Object>of(
                                    "userId", u.getId(), "emailMasked", masked, "role", m.getRole().name());
                        })
                .toList();
    }

    private static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***" + email.substring(at);
        }
        return email.charAt(0) + "***" + email.substring(at);
    }
}
