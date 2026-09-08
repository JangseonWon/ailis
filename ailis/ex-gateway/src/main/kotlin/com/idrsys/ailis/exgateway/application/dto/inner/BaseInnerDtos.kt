package com.idrsys.ailis.exgateway.application.dto.inner

import com.idrsys.ailis.exgateway.domain.enums.AttachedFileType
import java.time.LocalDateTime

/**
 * base-service 파일 스토리지 저장 결과 (POST /api/attachements/upload/{fileType} 응답 파싱)
 */
data class BaseStoredFileInfo(
    val filePath: String,
    val orgFileName: String,
    val realFileName: String,
    val fileExtension: String?,
    val fileSize: Long,
    val mimeType: String?
)

/**
 * base-service 첨부파일 정보 (GET /api/attachements/by-groupid/{groupId} 응답 파싱)
 */
data class BaseAttachedFileInfo(
    val attachedFileId: String,
    val filePath: String,
    val fileName: String,
    val orgFileName: String,
    val fileExtension: String?,
    val fileType: String? = null
)

// --- 내부 요청 DTO (POST /api/inner/attachements 요청 body) ---

data class BaseFileGroupSaveRequest(
    val attachedFileGroupId: String?,
    val newFiles: List<BaseFileSaveRequest>,
    val updater: String
)

data class BaseFileSaveRequest(
    val uploadType: String,
    val filePath: String,
    val orgFileName: String,
    val realFileName: String,
    val fileExtension: String?,
    val fileSize: Long,
    val mimeType: String?
)

data class AttachedFile(
    val attachedFileId: String,
    val attachedFileGroupId: String,
    val fileType: AttachedFileType,
    val filePath: String,
    val fileName: String,
    val orgFileName: String,
    val fileExtension: String?,
    val fileSize: Long,
    val mimeType: String?,
    val additionalInfoCd: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
