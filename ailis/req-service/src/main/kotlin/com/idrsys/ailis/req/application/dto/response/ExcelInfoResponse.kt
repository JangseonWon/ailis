package com.idrsys.ailis.req.application.dto.response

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

/**
 * 엑셀 변환 결과
 * @param payload JSON 문자열
 * @param procStatCd 처리 상태 코드 (VALID_OK / VALID_FAIL)
 * @param errMsg 에러 메시지 (null이면 에러 없음)
 */
data class TransformResult(
    val payload: String,
    val procStatCd: String,
    val errMsg: String?
)
