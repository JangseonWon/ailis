package com.idrsys.web.upload;

import org.springframework.core.io.InputStreamResource;
import org.springframework.web.multipart.MultipartFile;

public interface Uploader {
    AttachedFileDto upload(MultipartFile file, UploadType uploadType);

    boolean deleteFile(AttachedFileDto dto);

    InputStreamResource getObject(String fullPath, String bucketName);
}
