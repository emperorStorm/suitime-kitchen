package com.suitime.kitchen.service;

import com.suitime.kitchen.entity.FileResource;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ObjectStorageService {

    FileResource upload(MultipartFile file, String module);

    Resource load(String id);

    FileResource get(String id);
}
