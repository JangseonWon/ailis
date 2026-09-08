package com.idrsys.web.upload;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.MalformedURLException;
import java.util.Objects;
import java.util.UUID;

public class FileUploaderImpl implements Uploader {
    private static final Logger logger = LoggerFactory.getLogger(FileUploaderImpl.class);

    private final String uploadRoot;

    public FileUploaderImpl(String uploadRoot) {
        this.uploadRoot = uploadRoot;
    }

    @Override
    public AttachedFileDto upload(MultipartFile file, UploadType uploadType) {
        try {
            String savePath = uploadRoot + uploadType.getSavedPath();

            // 1. 업로드 폴더 없으면 생성
            chkUploadFolder(savePath);
            logger.debug("파일업로드 ===== 폴더 체크완료");

            // 2. 파일 업로드
            String saveFileNm = this.saveFile(savePath, file);
            logger.debug("파일업로드 ===== 저장파일명 : {}", saveFileNm);

            AttachedFileDto fileDto = new AttachedFileDto();
            fileDto.uploadType = uploadType;
            fileDto.filePath = uploadType.getSavedPath();
            fileDto.orgFileName = file.getOriginalFilename();
            fileDto.realFileName = saveFileNm;

            int extIdx = fileDto.orgFileName.lastIndexOf('.');
            fileDto.fileExtension = extIdx >= 0 && (extIdx + 1) < fileDto.orgFileName.length() ? fileDto.orgFileName.substring(extIdx + 1) : null;

            fileDto.fileSize = file.getSize();

            fileDto.mimeType = file.getContentType();
            fileDto.fileUrl = uploadType.getSavedPath() + File.separator + saveFileNm;
            fileDto.useYn = false;

            return fileDto;
        } catch(MalformedURLException ex) {
            throw new IllegalStateException("Upload file 저장 실패", ex);
        } catch(IOException ioex) {
            throw new IllegalStateException("Upload file 저장 실패", ioex);
        }
    }

    @Override
    public boolean deleteFile(AttachedFileDto attachedFile) {
        String fullPath = attachedFile.filePath + "/" + attachedFile.realFileName;
        return doCheckFileExists(fullPath) && deleteFile(fullPath);
    }


    @Override
    public InputStreamResource getObject(String fullPath, String bucketName) {
        if (doCheckFileExists(fullPath)) {
            var file = new File(fullPath);
            try {
                return new InputStreamResource(new FileInputStream(file));
            } catch (IOException ex) {
                throw new IllegalStateException("Download file 읽기 실패", ex);
            }
        } else {
            throw new IllegalStateException("대상 파일이 존재하지 않습니다.");
        }
    }

    /**
     * 업로드 폴더 체크
     */
    private void chkUploadFolder(final String folder) throws IllegalStateException, IOException
    {
        final File folderFile = new File(folder);
        if (!folderFile.exists())
        {
            folderFile.mkdirs();
        }
    }

    /**
     * 파일업로드 : 단건
     */
    private String saveFile(final String folder, final MultipartFile file) throws IllegalStateException, IOException
    {
        chkUploadFolder(folder);
        final String fileNm = doMakeUniqueFileName(folder, Objects.requireNonNull(file.getOriginalFilename()));
        final File saveFile = new File(folder + File.separator + fileNm);
        file.transferTo(saveFile);
        return fileNm;
    }

    /**
     * 파일업로드 : 멀티
     */
    private void saveFiles(final String folder, final MultipartFile[] files) throws IllegalStateException, IOException
    {
        chkUploadFolder(folder);
        // 파일업로드
        for (final MultipartFile getFile : files)
        {
            final String filePath = folder + File.separator + doMakeUniqueFileName(folder, Objects.requireNonNull(getFile.getOriginalFilename()));
            saveFile(filePath, getFile);
        }
    }

    /*
     * 파일명 생성
     */
    private String doMakeUniqueFileName(final String serverPath, final String fileName)
    {
        final int extIdx = fileName.lastIndexOf('.');
        final String extension = extIdx >= 0 ? fileName.substring(extIdx) : "";

        String uniqueFileName = null;
        boolean flag = true;
        while (flag)
        {
            uniqueFileName = getUniqueFileName();
            flag = doCheckFileExists(serverPath + uniqueFileName + extension);
        }
        return uniqueFileName + extension;
    }

    /*
     * 파일 존재 여부 확인
     */
    private boolean doCheckFileExists(final String fullPath)
    {
        return new File(fullPath).exists();
    }
    /*

     * unique 키 생성
     */
    private String getUniqueFileName()
    {
        return UUID.randomUUID().toString();
    }

    private boolean deleteFile(final String fullPath) {
        return new File(fullPath).delete();
    }
}
