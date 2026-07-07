package com.suitime.kitchen.service;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.ObjectMetadata;
import com.suitime.kitchen.common.BusinessException;
import com.suitime.kitchen.config.StorageProperties;
import com.suitime.kitchen.entity.FileResource;
import com.suitime.kitchen.mapper.FileResourceMapper;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService implements ObjectStorageService {

    private static final String OSS_STORAGE_TYPE = "oss";
    private static final DateTimeFormatter DATE_PATH_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;

    private final StorageProperties properties;
    private final FileResourceMapper fileResourceMapper;
    private final OSS ossClient;

    public FileStorageService(StorageProperties properties, FileResourceMapper fileResourceMapper, OSS ossClient) {
        this.properties = properties;
        this.fileResourceMapper = fileResourceMapper;
        this.ossClient = ossClient;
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
        String safeModule = cleanPathSegment(module).isBlank() ? "kitchen" : cleanPathSegment(module);
        String objectKey = safeModule + "/" + LocalDate.now().format(DATE_PATH_FORMATTER) + "/" + id + extension;
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(contentType);
            ossClient.putObject(properties.getOss().getBucket(), objectKey, file.getInputStream(), metadata);
        } catch (IOException | OSSException | ClientException e) {
            throw new BusinessException("文件上传 OSS 失败：" + e.getMessage());
        }
        FileResource resource = new FileResource();
        resource.setId(id);
        resource.setOriginalName(file.getOriginalFilename());
        resource.setContentType(contentType);
        resource.setModule(safeModule);
        resource.setPath(objectKey);
        resource.setSize(file.getSize());
        resource.setUrl(buildOssUrl(objectKey));
        resource.setStorageType(OSS_STORAGE_TYPE);
        fileResourceMapper.insertFile(resource);
        return resource;
    }

    @Override
    public Resource load(String id) {
        FileResource file = get(id);
        if (OSS_STORAGE_TYPE.equals(file.getStorageType())) {
            throw new BusinessException("OSS 文件请使用访问地址打开");
        }
        return new FileSystemResource(file.getPath());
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
        String name = trim(originalName);
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < name.length() - 1) {
            String extension = name.substring(dotIndex).toLowerCase().replaceAll("[^a-z0-9.]", "");
            return ".".equals(extension) ? ".jpg" : extension;
        }
        if ("image/png".equals(contentType)) {
            return ".png";
        }
        if ("image/webp".equals(contentType)) {
            return ".webp";
        }
        return ".jpg";
    }

    private String cleanPathSegment(String value) {
        return value == null ? "" : value.trim().replaceAll("[^a-zA-Z0-9_-]", "");
    }

    private String buildOssUrl(String objectKey) {
        return trimEndSlash(properties.getOss().getPublicBaseUrl()) + "/" + objectKey;
    }

    private String trimEndSlash(String value) {
        String text = trim(value);
        while (text.endsWith("/")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
