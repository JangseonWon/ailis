package com.idrsys.ailis.base.application.dto.request.attachedfile

data class AttachedFileCreateCommand(
    /**
     * 업로드 타입
     */
    val uploadType: String,

    /**
     * 추가정보코드(계약서, 견적서, 사업자등록증)
     */
    val additionalInfoCd: String? = null,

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
) {
    init {
        // Path Traversal 공격 방어: 상대 경로 차단
        require(!filePath.contains("..")) {
            "Invalid file path: relative path traversal detected in filePath='$filePath'"
        }

        // 파일명에 경로 구분자 포함 차단
        require(!realFileName.contains("/") && !realFileName.contains("\\")) {
            "Invalid file name: path separator not allowed in realFileName='$realFileName'"
        }

        // 원본 파일명도 검증 (XSS, 특수문자 공격 방어)
        require(!orgFileName.contains("/") && !orgFileName.contains("\\")) {
            "Invalid original file name: path separator not allowed in orgFileName='$orgFileName'"
        }

        // 파일 크기 검증
        require(fileSize > 0) {
            "Invalid file size: must be greater than 0, got $fileSize"
        }
    }
}

/**
 * 첨부파일 그룹 생성 요청
 * - 기존 파일 재사용 + 새 파일 추가를 통한 파일 그룹 생성
 */
data class AttachedFileGroupCreateCommand(
    /**
     * 재사용할 기존 파일 ID 목록
     */
//    val existingFileIds: List<String> = emptyList(),
    val attachedFileGroupId: String?,

    /**
     * 새로 업로드된 파일 정보 목록
     */
    val newFiles: List<AttachedFileCreateCommand> = emptyList()
) {
    init {
        require(newFiles.isNotEmpty()) {
            "새로 업로드한 파일이 없습니다."
        }
    }
}

/**
 * JWT 없이 내부 서비스에서 호출하는 첨부파일 그룹 생성 요청
 * - AttachedFileGroupCreateCommand + updater 포함
 */
data class AttachedFileGroupInnerCreateCommand(
    val attachedFileGroupId: String?,
    val newFiles: List<AttachedFileCreateCommand> = emptyList(),
    val updater: String
) {
    fun toGroupCreateCommand() = AttachedFileGroupCreateCommand(
        attachedFileGroupId = attachedFileGroupId,
        newFiles = newFiles
    )
}
