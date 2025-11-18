package com.idrsys.web.upload;

public interface UploadType {
    String getName();

    String getBucketName();

    String getBucketNameWithDelimeter();

    String getSavedPath();

    Boolean isSecureBucket();
}
