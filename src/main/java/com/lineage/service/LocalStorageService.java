package com.lineage.service;

import com.lineage.config.LineageProperties;
import com.lineage.web.ApiException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class LocalStorageService {

    private final LineageProperties props;

    public String saveTreeFile(Long treeId, MultipartFile file) throws IOException {
        var base = Path.of(props.getStorage().getLocalDir()).resolve("tree-" + treeId);
        Files.createDirectories(base);
        var ext = "";
        var original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        var name = UUID.randomUUID() + ext;
        var target = base.resolve(name);
        Files.copy(file.getInputStream(), target);
        return target.toString().replace("\\", "/");
    }

    public Path resolveExistingFile(Long treeId, String storageKey) {
        var base =
                Path.of(props.getStorage().getLocalDir())
                        .resolve("tree-" + treeId)
                        .toAbsolutePath()
                        .normalize();
        var target = Path.of(storageKey).toAbsolutePath().normalize();
        if (!target.startsWith(base)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid file path");
        }
        if (!Files.isRegularFile(target)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "File not found");
        }
        return target;
    }
}
