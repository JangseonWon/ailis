package com.idrsys.ailis.fotst.application.dto.request.excelReqInfo

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class ExcelReqInfoRegisterCommand(
    @field:NotBlank
    val excelInfoId: String,
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    @field:NotBlank
    val patNm: String,
    val hospChartNo: String? = null,
    val patGenderCd: String? = null,
    val patRrn1: String? = null,
    val patAge: Int? = null,
    val patBday: String? = null,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val memo: String? = null,
    val spcmTakeDt: LocalDate? = null,
    @field:NotBlank
    val tstReqDivCd: String = "RQDV_NR",
    @field:NotBlank
    val tstReqStatCd: String = "RQST_S",
    @field:NotBlank
    val reportLanCd: String = "LG_KO",
    @field:Valid
    @field:NotNull
    val tstItems: List<TstItemRegisterCommand>,
    @field:Valid
    val refItems: List<RefItemRegisterCommand>? = null,
    val awbCom: String? = null,
    val awbNo: String? = null,
)

data class TstItemRegisterCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)

data class RefItemRegisterCommand(
    @field:NotBlank
    val refCd: String,
    @field:NotBlank
    val refCont: String
)

/**
 * 엑셀 파일 전체 행 의뢰 일괄 등록 Command
 * - 해외 FO 저장 시 사용: 전체 행이 검증 통과 상태여야 하며, 의뢰대기(RQST_W)로 등록됨
 */
data class ExcelReqInfoRegisterAllCommand(
    @field:NotBlank
    val excelInfoId: String,
    @field:NotBlank
    val tstReqDivCd: String = "RQDV_NR",
    @field:NotBlank
    val reportLanCd: String = "LG_EN",
)

/**
 * 엑셀 행 재검증(수정 후 저장) Command
 * - 프론트에서 수정된 행만 골라서 보냄 (부하 감소)
 */
data class ExcelReqInfoRevalidateCommand(
    @field:NotBlank
    val excelInfoId: String,
    @field:Valid
    @field:NotNull
    val rows: List<ExcelReqInfoRevalidateRowCommand>
)

data class ExcelReqInfoRevalidateRowCommand(
    @field:NotBlank
    val excelReqInfoId: String,
    val rowNo: Int,
    @field:NotNull
    val cells: Map<Int, String>
)
