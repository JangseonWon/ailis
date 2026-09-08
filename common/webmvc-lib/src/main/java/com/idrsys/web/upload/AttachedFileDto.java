package com.idrsys.web.upload;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * Created by hong on 2018. 5. 31..
 */
public class AttachedFileDto {
    public Long fileDtlSeq;

    public UploadType uploadType;

    public String filePath;

    public String orgFileName;

    public String realFileName;

    public String fileExtension;

    public Long fileSize;

    public String mimeType;

    public String fileUrl;

    public String fileDesc;

    public MultipartFile multipartFile;

    // 삭제여부
    public boolean useYn;

    // 등록/수정 로그
    public String creater;
    public String updater;

    public LocalDateTime createDt;
    public LocalDateTime updateDt;

}
