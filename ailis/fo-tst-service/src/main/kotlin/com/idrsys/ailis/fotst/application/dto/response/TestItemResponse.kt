package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class TestItemResponse(
    val tstCd: String,
    val tstLargeCateCd: String,
    val tstMediumCateCd: String,
    val startDt: LocalDate,
    val endDt: LocalDate,
    val useYn: Boolean,
    val reqPossYn: Boolean,
    val webKorYn: Boolean,
    val webEngYn: Boolean,
    val tstNm: String,
    val tstAbbrNm: String,
    val tstEngNm: String,
    val tstEngAbbrNm: String,
    val tstIntNm: String?,
    val rstTypeShortYn: Boolean,
    val rstTypeLongYn: Boolean,
    val rstTypeFileYn: Boolean,
    val rstTypeUrlYn: Boolean,
    val diseaseCd: String?,
    val tstMethodCd: String?,
    val refVal: String?,
    val engRefVal: String?,
    val clncSgnf: String?,
    val engClncSgnf: String?,
    val tstDesc: String?,
    val tstEngDesc: String?,
    val tstDayweek: String?,
    val tstTatday: Int?,
    val insuApplyCd: String?,
    val insuCd: String?,
    val insuCateNo: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class TestItemSimpleResponse(
    val tstCd: String,
    val tstNm: String,
    val insuCd: String? = null,
    val tstDayweek: String? = null,
    val tstTatday: Int? = null,
    val isOpenGenome: Boolean = false,
    val isOpenLabs: Boolean = false,
    val custTstCd: String? = null,
    val custTstNm: String? = null
)

data class TestItemLogsResponse(
    val itemHstId: String,
    val hstDesc: String,
    val tstCd: String,
    val tstNm: String,
    val editContents: String,
    val editBy: String,
    val editAt: LocalDateTime
)

data class TestItemAutoCompleteResponse(
    val tstCd: String,
    val tstNm: String,
    val tstAbbrNm: String?
)
