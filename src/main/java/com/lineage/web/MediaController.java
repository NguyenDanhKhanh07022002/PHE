package com.lineage.web;

import com.lineage.service.LocalStorageService;
import com.lineage.service.MediaItemService;
import com.lineage.service.TreeAccessService;
import com.lineage.web.dto.MediaDtos;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/trees/{treeId}/media")
@RequiredArgsConstructor
public class MediaController {

    private final MediaItemService mediaItemService;
    private final LocalStorageService localStorageService;
    private final TreeAccessService treeAccessService;

    @GetMapping
    List<MediaDtos.MediaItemResponse> list(
            @PathVariable Long treeId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long personId) {
        return mediaItemService.list(treeId, year, personId);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    MediaDtos.MediaItemResponse upload(
            @PathVariable Long treeId,
            @RequestParam(required = false) Integer year,
            @RequestPart("file") MultipartFile file) {
        return mediaItemService.upload(treeId, year, file, treeAccessService.currentUser().getUser());
    }

    @PostMapping("/drive")
    MediaDtos.MediaItemResponse drive(
            @PathVariable Long treeId,
            @RequestParam(required = false) Integer year,
            @RequestParam String storageKey) {
        return mediaItemService.registerDrive(
                treeId, year, storageKey, treeAccessService.currentUser().getUser());
    }

    @PatchMapping("/{mediaId}/tags")
    MediaDtos.MediaItemResponse tag(
            @PathVariable Long treeId,
            @PathVariable Long mediaId,
            @Valid @RequestBody MediaDtos.MediaTagRequest req) {
        return mediaItemService.tag(treeId, mediaId, req, treeAccessService.currentUser().getUser());
    }

    @DeleteMapping("/{mediaId}")
    void delete(@PathVariable Long treeId, @PathVariable Long mediaId) {
        mediaItemService.delete(treeId, mediaId, treeAccessService.currentUser().getUser());
    }

    @GetMapping("/file")
    ResponseEntity<Resource> file(@PathVariable Long treeId, @RequestParam String key) {
        treeAccessService.requireMembership(treeId);
        var path = localStorageService.resolveExistingFile(treeId, key);
        var res = new FileSystemResource(path);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + path.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(res);
    }
}
