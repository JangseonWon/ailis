package com.idrsys.ailis.fotst.application.dto.query

import java.time.LocalDateTime

data class ExcelInfoInfo(
    val excelInfoId: String,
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
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
