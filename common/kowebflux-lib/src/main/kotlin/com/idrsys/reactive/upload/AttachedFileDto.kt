package com.idrsys.reactive.upload

/**
 * 첨부파일 정보 DTO
 *
 * 파일 업로드/다운로드 시 사용되는 파일 메타데이터를 담는 데이터 클래스
 */
data class AttachedFileDto(
    /**
     * 업로드 타입
     */
    val uploadType: UploadType,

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
