package com.idrsys.ailis.req.application.dto.request.excelReqInfo

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonToken
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 엑셀 숫자 필드를 String/Number 모두 허용하는 역직렬화기
 * - 엑셀 행 payload는 모든 값이 String으로 오므로 "25" → 25 변환 필요
 */
class FlexibleIntDeserializer : JsonDeserializer<Int?>() {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Int? {
        return when (p.currentToken) {
            JsonToken.VALUE_NUMBER_INT -> p.intValue
            JsonToken.VALUE_STRING -> p.text.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
            else -> null
        }
    }
    override fun getNullValue(ctxt: DeserializationContext): Int? = null
}

/**
 * 엑셀 의뢰 등록 Command
 * - 프론트엔드에서 받는 payload를 기반으로 TstRequestSaveCommand를 생성하기 위한 DTO
 */
data class ExcelReqInfoRegisterCommand(
    @field:NotBlank
    val excelInfoId: String,
    @field:NotBlank
    val excelReqInfoId: String,
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    @field:NotBlank
    val patNm: String,
    val hospChartNo: String? = null,
    val patGenderCd: String? = null,
    val patRrn1: String? = null,
    val patRrn2: String? = null,
    @JsonDeserialize(using = FlexibleIntDeserializer::class)
    val patAge: Int? = null,
    val patBday: String? = null,
    val patEmail: String? = null,
    val directAcctBar: String? = null,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val memo: String? = null,
    val tstReqDt: LocalDate? = null,
    val spcmTakeDt: String? = null,  // YYYYMMDD, YYYY-MM-DD, ISO DateTime 등 다양한 형식 허용
    @field:NotBlank
    val tstReqDivCd: String = "RQDV_NR",  // 의뢰구분 (기본값: 일반의뢰)
    @field:NotBlank
    val reportLanCd: String = "LG_KO",    // 결과지 언어 (기본값: 한국어)
    @field:Valid
    @field:NotNull
    val tstItems: List<TstItemRegisterCommand>,
    @field:Valid
    val refItems: List<RefItemRegisterCommand>? = null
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

/**
 * 검사항목 등록 Command
 */
data class TstItemRegisterCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)

/**
 * 참조항목 등록 Command
 */
data class RefItemRegisterCommand(
    @field:NotBlank
    val refCd: String,
    @field:NotBlank
    val refCont: String
)

data class ExcelReqInfoUpdateCommand(
    val uploadFileInfoId: String,
    val reqCreateYn: Boolean,
    val reqCreateDtime: LocalDateTime?,
    val reqCreatorId: String?,
    val tstReqDt: LocalDate,
    val tstReqNo: String,
    val custCd: String,
    val directAcctCd: String,
    val mediSbjtCd: String,
    val mediSbjtNm: String,
    val patNm: String,
    val patAge: Int,
    val patGenderCd: String,
    val patRrn1: String,
    val patRrn2: String?,
    val patRrn3: String?,
    val patRrn4: String,
    val patRrn5: String,
    val hospChartNo: String,
    val sikRoom: String,
    val drNm: String,
    val memo: String,
    val spcmTakeDt: LocalDate?,
    val tstCd: String?,
    val spcmCd: String,
    val custTstCd: String,
    val custTstNm: String,
    val etcData1: String,
    val etcData2: String,
    val etcData3: String,
    val etcData4: String,
    val etcData5: String,
    val regDivCd: String,
    val hospBarcodeNo: String,
    val ifSeq: Long?
)