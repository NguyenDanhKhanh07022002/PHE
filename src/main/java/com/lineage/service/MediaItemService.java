package com.lineage.service;

import com.lineage.domain.MediaItem;
import com.lineage.domain.MediaSource;
import com.lineage.domain.User;
import com.lineage.repo.FamilyTreeRepository;
import com.lineage.repo.MediaItemRepository;
import com.lineage.repo.PersonRepository;
import com.lineage.web.ApiException;
import com.lineage.web.dto.MediaDtos;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class MediaItemService {

    private final MediaItemRepository mediaItemRepository;
    private final TreeAccessService accessService;
    private final FamilyTreeRepository familyTreeRepository;
    private final PersonRepository personRepository;
    private final LocalStorageService localStorageService;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public List<MediaDtos.MediaItemResponse> list(Long treeId, Integer year, Long personId) {
        accessService.requireMembership(treeId);
        List<MediaItem> list;
        if (personId != null) {
            list = mediaItemRepository.findByTreeIdAndTaggedPerson(treeId, personId);
        } else if (year != null) {
            list = mediaItemRepository.findByTreeIdAndYearOrderByCreatedAtDesc(treeId, year);
        } else {
            list = mediaItemRepository.findByTreeIdOrderByYearDescCreatedAtDesc(treeId);
        }
        return list.stream().map(this::toDto).toList();
    }

    @Transactional
    public MediaDtos.MediaItemResponse upload(Long treeId, Integer year, MultipartFile file, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        String key;
        try {
            key = localStorageService.saveTreeFile(treeId, file);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Lưu file thất bại");
        }
        var url = "/api/trees/" + treeId + "/media/file?key=" + java.net.URLEncoder.encode(key, java.nio.charset.StandardCharsets.UTF_8);
        var m =
                mediaItemRepository.save(
                        MediaItem.builder()
                                .tree(tree)
                                .year(year)
                                .storageKey(key)
                                .publicUrl(url)
                                .source(MediaSource.UPLOAD)
                                .build());
        activityService.log(tree, actor, "MEDIA_UPLOAD", "MediaItem", m.getId(), key);
        return toDto(m);
    }

    @Transactional
    public MediaDtos.MediaItemResponse tag(Long treeId, Long mediaId, MediaDtos.MediaTagRequest req, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var m = load(treeId, mediaId);
        m.getTaggedPeople().clear();
        if (req.personIds() != null) {
            for (Long pid : req.personIds()) {
                var p =
                        personRepository
                                .findById(pid)
                                .filter(x -> x.getTree().getId().equals(treeId))
                                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid person"));
                m.getTaggedPeople().add(p);
            }
        }
        activityService.log(tree, actor, "MEDIA_TAG", "MediaItem", mediaId, null);
        return toDto(mediaItemRepository.save(m));
    }

    @Transactional
    public void delete(Long treeId, Long mediaId, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var m = load(treeId, mediaId);
        activityService.log(tree, actor, "MEDIA_DELETE", "MediaItem", mediaId, null);
        mediaItemRepository.delete(m);
    }

    public MediaItem load(Long treeId, Long mediaId) {
        return mediaItemRepository
                .findById(mediaId)
                .filter(x -> x.getTree().getId().equals(treeId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Media not found"));
    }

    private MediaDtos.MediaItemResponse toDto(MediaItem m) {
        var ids = m.getTaggedPeople().stream().map(p -> p.getId()).sorted().toList();
        return new MediaDtos.MediaItemResponse(
                m.getId(), m.getTree().getId(), m.getYear(), m.getPublicUrl(), m.getSource(), ids);
    }

    /** Register metadata for a file already imported (e.g. Google Drive). */
    @Transactional
    public MediaDtos.MediaItemResponse registerDrive(Long treeId, Integer year, String storageKey, User actor) {
        accessService.requireCanEdit(treeId);
        var tree =
                familyTreeRepository
                        .findById(treeId)
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tree not found"));
        var url =
                "/api/trees/"
                        + treeId
                        + "/media/file?key="
                        + java.net.URLEncoder.encode(storageKey, java.nio.charset.StandardCharsets.UTF_8);
        var m =
                mediaItemRepository.save(
                        MediaItem.builder()
                                .tree(tree)
                                .year(year)
                                .storageKey(storageKey)
                                .publicUrl(url)
                                .source(MediaSource.GOOGLE_DRIVE)
                                .build());
        activityService.log(tree, actor, "MEDIA_DRIVE", "MediaItem", m.getId(), storageKey);
        return toDto(m);
    }
}
