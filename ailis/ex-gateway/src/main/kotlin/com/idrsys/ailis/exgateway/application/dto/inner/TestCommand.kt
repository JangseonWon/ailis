package com.idrsys.ailis.exgateway.application.dto.inner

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

data class TestItemRefResponse(
    val refItemId: String,
    val tstCd: String,
    val refCd: String,
    val refCateCd: String?,
    val sortOrder: Int?,
    val refNm: String,
    val refEngNm: String?,
    val estlYn: Boolean
)

data class TestItemSpecimenListResponse(
    val spcmId: String,
    val tstCd: String,
    val spcmCd: String,
    val spcmNm: String?,
    val sortOrder: Int,
    val estlYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String?,
    val updateDtime: LocalDateTime?
)

data class TestAggregate(
    val tstCdDetail: TestItemResponse,
    val refDetail: List<TestItemRefResponse>,
    val spcmCd: String
)
data class TstServiceRefItemsResponse(
    val refCd: String,
    val refNm: String,
    val refEngNm: String
)

data class TestItemRefDetailItemsResponse(
    val tstCd: String,
    val refItems: List<RefItemDetail>
)

data class RefItemDetail(
    val refCd: String,
    val refNm: String,
    val refEngNm: String?,
    val estlYn: Boolean,
    val dataFormat: String?
)