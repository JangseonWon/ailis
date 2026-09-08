package com.idrsys.ailis.fotst.application.dto.response

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "엑셀 파일 업로드 처리 응답")
data class ExcelProcessUploadResponse(
    @Schema(description = "엑셀 정보 ID")
    val excelInfoId: String,

    @Schema(description = "처리 요약")
    val summary: ExcelProcessSummary,

    @Schema(description = "행별 처리 결과")
    val rows: List<ExcelReqInfoRowResponse>
)

@Schema(description = "엑셀 처리 요약")
data class ExcelProcessSummary(
    @Schema(description = "총 행 수")
    val totalRowCount: Int,

    @Schema(description = "성공 행 수")
    val successRowCount: Int,

    @Schema(description = "실패 행 수")
    val failRowCount: Int
)

@Schema(description = "엑셀 행별 처리 결과")
data class ExcelReqInfoRowResponse(
    @Schema(description = "엑셀 행 ID (수정 후 저장 시 이 ID로 대상 행을 특정함)")
    val excelReqInfoId: String,

    @Schema(description = "행 번호")
    val rowNo: Int,

    @Schema(description = "처리 상태 코드 (VALID_OK, VALID_FAIL, REQ_CREATED, REQ_FAIL)")
    val procStatCd: String,

    @Schema(description = "에러 메시지")
    val errMsg: String?,

    @Schema(description = "payload JSON")
    val payload: String
)

@Schema(description = "엑셀 파일 전체 행 의뢰 일괄 등록 응답")
data class ExcelRegisterAllResponse(
    @Schema(description = "등록된 의뢰 건수")
    val registeredCount: Int
)

@Schema(description = "엑셀 행 재검증(수정 후 저장) 응답")
data class ExcelReqInfoRevalidateResponse(
    @Schema(description = "처리 요약")
    val summary: ExcelProcessSummary,

    @Schema(description = "행별 처리 결과")
    val rows: List<ExcelReqInfoRowResponse>
)
