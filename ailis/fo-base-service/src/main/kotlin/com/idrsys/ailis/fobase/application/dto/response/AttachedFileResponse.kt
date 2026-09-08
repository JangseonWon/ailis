package com.idrsys.ailis.fobase.application.dto.response

import com.idrsys.ailis.fobase.domain.enums.AttachedFileType
import org.springframework.data.relational.core.mapping.Column
import java.time.LocalDateTime

data class AttachedFileResponse(
    val attachedFileGroupId: String
)

data class AttachedFileGroupResponse(
    val atchFileGrupId: String,
    val files: List<PatientAttachedFileResponse>
)

data class PatientAttachedFileResponse(
    val atchFileId: String,
    val addInfoCd: String
)

data class AttachedFileAddUserResponse (
    val attachedFileId: String?,
    val attachedFileGroupId: String?,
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
    val creatorNm: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updaterNm: String,
    val updateDtime: LocalDateTime
)