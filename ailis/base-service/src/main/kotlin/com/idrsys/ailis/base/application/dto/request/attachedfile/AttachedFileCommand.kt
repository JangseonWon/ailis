package com.idrsys.ailis.base.application.dto.request.attachedfile

import com.idrsys.reactive.upload.UploadType

data class AttachedFileCreateCommand(
    /**
     * 업로드 타입
     */
    val uploadType: String,

    /**
     * 파일 저장 경로
     */
    val filePath: String,

    /**
     * 원본 파일명
     */
    val orgFileName: String,

    /**
     * 실제 저장된 파일명 (UUID 등으로 생성된 고유 파일명)
     */
    val realFileName: String,

    /**
     * 파일 확장자
     */
    val fileExtension: String? = null,

    /**
     * 파일 크기 (bytes)
     */
    val fileSize: Long,

    /**
     * MIME 타입
     */
    val mimeType: String? = null,

    /**
     * 사용 여부
     */
    val useYn: Boolean = true
)
