package com.suitime.kitchen.controller;

import com.suitime.kitchen.common.ApiResponse;
import com.suitime.kitchen.entity.FileResource;
import com.suitime.kitchen.service.ObjectStorageService;
import java.net.URI;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/file")
public class FileController {

    private final ObjectStorageService objectStorageService;

    public FileController(ObjectStorageService objectStorageService) {
        this.objectStorageService = objectStorageService;
    }

    @PostMapping("/upload")
    public ApiResponse<FileResource> upload(@RequestParam("file") MultipartFile file,
                                           @RequestParam(value = "module", required = false) String module) {
        return ApiResponse.success("上传成功", objectStorageService.upload(file, module));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> file(@PathVariable String id) {
        FileResource file = objectStorageService.get(id);
        if ("oss".equals(file.getStorageType())) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(file.getUrl()))
                    .build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getOriginalName() + "\"")
                .contentType(resolveMediaType(file.getContentType()))
                .body(objectStorageService.load(id));
    }

    private MediaType resolveMediaType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        return MediaType.parseMediaType(contentType);
    }
}
