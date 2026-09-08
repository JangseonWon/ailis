package com.idrsys.ailis.req.application.dto.request.tstRequest

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalDateTime

/*
* 접수 검사의뢰 저장 start
*/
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
    val spcmStatCd: String= "SPCM_ST_S00", // 검체 상태 코드 (기본값: SPCM_ST_S00)
    @field:Valid
    val tstItems: List<TstItemSaveCommand>? = null,
    @field:Valid
    val specimens: List<SpcmSaveCommand>? = null,
    @field:Valid
    val refItems: List<RefItemSaveCommand>? = null,
    @field:NotBlank
    val hstCd: String,                  // front 에서 값 받아옴
    val hstMemo: String? = null,
)
/*
* 검사항목
*/
data class TstItemSaveCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)
/*
* 검체항목
*/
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
/*
* 참조항목
*/
// field:Not blank 제거
data class RefItemSaveCommand(
    val refCd: String,
    val refCont: String
)
/*
* 접수 검사의뢰 저장 end
*/

/*
* 참조항목 추가/수정 전용 command
*/
// field:Valid 제거
data class RefItemAddCommand(
    val refItems: List<RefItemSaveCommand>,
    @field:NotBlank
    val hstCd: String,
    val hstMemo: String? = null
)

data class RefItemDeleteCommand(
    val refCds: List<String>,
    @field:NotBlank
    val hstCd: String,
    val hstMemo: String? = null
)


