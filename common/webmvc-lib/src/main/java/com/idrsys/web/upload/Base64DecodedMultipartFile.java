package com.idrsys.web.upload;

import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Base64;

public class Base64DecodedMultipartFile implements MultipartFile {
    private final byte[] fileContent;
    private final String fileName;
    private final String contentType;

    public Base64DecodedMultipartFile(String fileContent, String orgFileName) {
        this(fileContent == null ? null : Base64.getDecoder().decode(fileContent), orgFileName);
    }

    public Base64DecodedMultipartFile(byte[] fileContent, String orgFileName) {
        if (fileContent == null) {
            throw new IllegalArgumentException("fileContent cannot be null");
        }

        if (orgFileName == null || orgFileName.isEmpty()) {
            throw new IllegalArgumentException("filename cannot be null or empty");
        }

        this.fileContent = fileContent;
        this.fileName = orgFileName;

        int extIdx = orgFileName.lastIndexOf('.');
        String ext = extIdx >= 0 ? orgFileName.substring(extIdx + 1).toLowerCase() : "";
        switch (ext) {
            case "jpg":
            case "jpeg":
                this.contentType = MediaType.IMAGE_JPEG_VALUE;
                break;
            case "png":
                this.contentType = MediaType.IMAGE_JPEG_VALUE;
                break;
            case "gif":
                this.contentType = MediaType.IMAGE_JPEG_VALUE;
                break;
            default:
                this.contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public String getOriginalFilename() {
        return fileName;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public boolean isEmpty() {
        return fileContent == null || fileContent.length == 0;
    }

    @Override
    public long getSize() {
        return fileContent.length;
    }

    @Override
    public byte[] getBytes() throws IOException {
        return fileContent;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(fileContent);
    }

    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {
        new FileOutputStream(dest).write(fileContent);
    }

}
