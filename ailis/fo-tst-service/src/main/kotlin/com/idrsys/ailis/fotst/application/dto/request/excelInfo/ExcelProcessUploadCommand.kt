package com.idrsys.ailis.fotst.application.dto.request.excelInfo

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "엑셀 파일 업로드 처리 요청")
data class ExcelProcessUploadCommand(
    @Schema(description = "고객코드")
    val custCd: String,

    @Schema(description = "첨부파일 그룹 ID")
    val atchFileGrupId: String
)
