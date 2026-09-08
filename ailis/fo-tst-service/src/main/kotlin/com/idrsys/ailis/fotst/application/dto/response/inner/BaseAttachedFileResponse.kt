package com.idrsys.ailis.fotst.application.dto.response.inner

import java.time.LocalDateTime

data class BaseAttachedFileResponse(
    val attachedFileId: String?,
    val attachedFileGroupId: String?,
    val fileType: String,
    val filePath: String,
    val fileName: String,
    val orgFileName: String,
    val fileExtension: String?,
    val fileSize: Long,
    val mimeType: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class AttachedFileGroupResponse(
    val atchFileGrupId: String,
    val files: List<PatientAttachedFileResponse>
)

data class PatientAttachedFileResponse(
    val atchFileId: String,
    val addInfoCd: String
)
