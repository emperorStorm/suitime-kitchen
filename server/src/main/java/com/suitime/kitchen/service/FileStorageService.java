package com.suitime.kitchen.service;

import com.suitime.kitchen.common.BusinessException;
import com.suitime.kitchen.config.StorageProperties;
import com.suitime.kitchen.entity.FileResource;
import com.suitime.kitchen.mapper.FileResourceMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService implements ObjectStorageService {

    private final StorageProperties properties;
    private final FileResourceMapper fileResourceMapper;

    public FileStorageService(StorageProperties properties, FileResourceMapper fileResourceMapper) {
        this.properties = properties;
        this.fileResourceMapper = fileResourceMapper;
    }

    @Override
    public FileResource upload(MultipartFile file, String module) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType();
        if (!contentType.startsWith("image/")) {
            throw new BusinessException("当前仅支持图片上传");
        }
        String id = UUID.randomUUID().toString().replace("-", "");
        String extension = resolveExtension(file.getOriginalFilename(), contentType);
        String safeModule = clean(module).isBlank() ? "kitchen" : clean(module);
        Path dir = Path.of(properties.getUploadDir(), safeModule);
        Path target = dir.resolve(id + extension);
        try {
            Files.createDirectories(dir);
            file.transferTo(target);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败：" + e.getMessage());
        }
        FileResource resource = new FileResource();
        resource.setId(id);
        resource.setOriginalName(file.getOriginalFilename());
        resource.setContentType(contentType);
        resource.setModule(safeModule);
        resource.setPath(target.toAbsolutePath().toString());
        resource.setSize(file.getSize());
        resource.setUrl(properties.getPublicBaseUrl() + "/api/file/" + id);
        fileResourceMapper.insertFile(resource);
        return resource;
    }

    @Override
    public Resource load(String id) {
        return new FileSystemResource(get(id).getPath());
    }

    @Override
    public FileResource get(String id) {
        FileResource file = fileResourceMapper.selectFileById(id);
        if (file == null) {
            throw new BusinessException("文件不存在");
        }
        return file;
    }

    private String resolveExtension(String originalName, String contentType) {
        String name = clean(originalName);
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < name.length() - 1) {
            return name.substring(dotIndex).toLowerCase();
        }
        if ("image/png".equals(contentType)) {
            return ".png";
        }
        if ("image/webp".equals(contentType)) {
            return ".webp";
        }
        return ".jpg";
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
