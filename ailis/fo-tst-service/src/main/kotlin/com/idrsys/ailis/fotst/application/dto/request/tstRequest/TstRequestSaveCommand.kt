package com.idrsys.ailis.fotst.application.dto.request.tstRequest

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalDateTime

data class TstRequestSaveCommand(
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    @field:NotNull
    val tstReqDt: LocalDate,
    @field:NotNull
    val tstReqNo: Long,
    val tstReqPathCd: String? = null,
    @field:NotBlank
    val tstReqDivCd: String,
    @field:NotBlank
    val tstReqStatCd: String,
    @field:NotBlank
    val patNm: String,
    val patRrn1: String? = null,
    val patRrn2: String? = null,
    val patGenderCd: String? = null,
    val patBday: LocalDate? = null,
    val patAge: Int? = null,
    val patEmail: String? = null,
    val directAcctBar: String? = null,
    val hospChartNo: String? = null,
    val memo: String? = null,
    @field:NotBlank
    val reportLanCd: String,
    val remark: String? = null,
    val reqRegYn: Boolean = false,
    val agmtRegYn: Boolean = false,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val spcmTakeDt: LocalDate? = null,
    val spcmCnt: Int? = null,
    val spcmStatCd: String = "SPCM_ST_S00",
    @field:Valid
    val tstItems: List<TstItemSaveCommand>? = null,
    @field:Valid
    val specimens: List<SpcmSaveCommand>? = null,
    @field:Valid
    val refItems: List<RefItemSaveCommand>? = null,
    @field:NotBlank
    val hstCd: String,
    val hstMemo: String? = null,
)

data class TstItemSaveCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null,
    val awbCom: String? = null,
    val awbNo: String? = null,
    val tstReqStatCd: String? = null,
)

data class SpcmSaveCommand(
    @field:NotNull
    val spcmNo: Int,
    @field:NotBlank
    val spcmCd: String,
    @field:NotBlank
    val spcmStatCd: String,
    val spcmMemo: String? = null,
    val spcmTakeDt: LocalDate? = null,
    val spcmStrgDtime: LocalDateTime? = null,
    val removeYn: Boolean = false
)

data class RefItemSaveCommand(
    val refCd: String,
    val refCont: String
)

data class TstRequestSearchParam(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
)
