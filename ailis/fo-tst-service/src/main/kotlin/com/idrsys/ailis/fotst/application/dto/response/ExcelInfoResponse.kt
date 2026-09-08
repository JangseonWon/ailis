package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDateTime

data class ExcelInfoResponse(
    val excelInfoId: String?,
    val custCd: String,
    val reqCreateYn: Boolean,
    val reqCreateDtime: LocalDateTime?,
    val reqCreatorId: String?,
    val uploadFileNm: String,
    val uploadFilePath: String,
    val saveFileNm: String,
    val uploadDtime: LocalDateTime,
    val uploadUserId: String,
    val fileExt: String,
    val fileSize: Int,
    val atchFileGrupId: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class ExcelInfoListResponse(
    val excelInfoId: String
)

data class ErrEntry(
    val code: String,
    val msg: String,
    val args: List<String>
)

data class TransformResult(
    val payload: String,
    val procStatCd: String,
    val errEntries: List<ErrEntry>?
)
