package com.idrsys.web.upload;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Objects;
import java.util.UUID;

public class S3UploaderImpl implements Uploader {
    private static Logger log = LoggerFactory.getLogger(S3UploaderImpl.class);

    private final AmazonS3 s3Client;

    private final String uploadRoot;

    public S3UploaderImpl(AmazonS3 s3Client, String uploadRoot) {
        this.s3Client = s3Client;
        this.uploadRoot = uploadRoot;
    }

    @Override
    public AttachedFileDto upload(MultipartFile file, UploadType uploadType) {
        try {
            String filename = Objects.requireNonNull(file.getOriginalFilename());
            int extIdx = filename.lastIndexOf('.');
            String ext = extIdx >= 0 ? filename.substring(extIdx) : null;

            String savedFileName = UUID.randomUUID().toString() + "-" + System.currentTimeMillis() + (ext != null ? ext : "");
            String savedPath = uploadType.getSavedPath() + "/" + savedFileName;

            //CloudFront 설정으로 인하여 s3Client 보내는 방식이 수정됨.
            //우리가 보내는 주소는 bucketName + /upload/display/img 등등 /upload path가 붙게 되는데
            //cloudFront 주소 + /display/img (/upload path) 형태로 파일을 요청해야하므로 변경이 필요함.
            //현재는 퇴근시간이 급박하여 savedPath는 공통으로 두고, key값 (aws요청시에만 uploadAwsRoot를 붙여서 보내고
            //그뒤의 로직은 건들지 않는식으로 구현.
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            if (uploadType.isSecureBucket()) {
                // 공개 유형이 아닌 bucket에는 PublicRead ACL 딱지를 붙이지 않는다.
                s3Client.putObject(new PutObjectRequest(uploadType.getBucketName(), uploadRoot + savedPath, file.getInputStream(), metadata));
            } else {
                // 공개 유형 bucket. PublicRead ACL을 지정해야 access 가능 함.
                s3Client.putObject(new PutObjectRequest(uploadType.getBucketName(), uploadRoot + savedPath, file.getInputStream(), metadata).withCannedAcl(CannedAccessControlList.PublicRead));
            }

            AttachedFileDto dto = new AttachedFileDto();
            dto.uploadType = uploadType;
            dto.filePath = uploadType.getSavedPath();
            dto.fileExtension = StringUtils.isNotEmpty(ext) ? ext.substring(1) : ext;
            dto.orgFileName = filename;
            dto.realFileName = savedFileName;
            dto.fileSize = file.getSize();
            dto.mimeType = file.getContentType();
            dto.fileUrl = uploadType.getSavedPath();
            dto.useYn = false;

            return dto;
        } catch(IOException ex) {
            throw new IllegalStateException("S3 Upload 실패", ex);
        }
    }

    @Override
    public boolean deleteFile(AttachedFileDto attachedFile) {
        String fullPath = attachedFile.filePath + "/" + attachedFile.realFileName;
//        return (fullPath) ? deleteFile(fullPath) : false;
        if (s3Client.doesObjectExist(attachedFile.uploadType.getBucketName(), fullPath)) {
            s3Client.deleteObject(attachedFile.uploadType.getBucketName(), fullPath);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public InputStreamResource getObject(String fullPath, String bucketName) {
        if (s3Client.doesObjectExist(bucketName, fullPath)) {;
            var s3Obj = s3Client.getObject(new GetObjectRequest(bucketName, fullPath));
            return new InputStreamResource(s3Obj.getObjectContent());
        } else {
            throw new IllegalArgumentException("대상 파일이 존재하지 않습니다.");
        }
    }
}
