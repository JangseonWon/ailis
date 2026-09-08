package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDateTime

// base-service의 AttachedFile 응답을 위한 DTO
data class BaseServiceAttachedFile(
    val attachedFileId: String,
    val attachedFileGroupId: String?,
    val fileType: String, // Enum 대신 String으로 받음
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
