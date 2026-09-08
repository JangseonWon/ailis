package com.idrsys.ailis.tst.application.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

// --- Test Item ---

data class TestItemSearchParam(
    val deptCd: String?,
    val tstLargeCateCd: String?,
    val tstMediumCateCd: String?,
    val useYn: Boolean?,
    val keyword: String? = null
)

data class TestItemAllSearchParam(
    val useYn: Boolean? = null,
    val reqPossYn: Boolean? = null
)

data class TestItemAutoCompleteParam(
    val keyword: String
)

data class TestItemRegisterRequest(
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
    val tstSubYn: Boolean = false
)

data class TestItemUpdateRequest(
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
    val tstSubYn: Boolean = false,
    val updateReason: String?
)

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
    val tstSubYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class TestItemSimpleResponse(
    val tstCd: String,
    val tstNm: String
)

data class TestItemListRow(
    val tstCd: String,
    val tstNm: String,
    val tstLargeCateCd: String,
    val useYn: Boolean,
    val tstSubYn: Boolean,
    val deptCd: String?
)

data class TestItemListResponse(
    val tstCd: String,
    val tstNm: String,
    val tstLargeCateCd: String,
    val tstLargeCateNm: String,
    val useYn: Boolean,
    val tstSubYn: Boolean,
    val deptNm: String? = null
)

// --- Standard Charge ---

data class StandardChargeRegisterRequest(
    val tstCd: String,
    val applyStartDt: LocalDate,
    val applyEndDt: LocalDate,
    val insuCd: String?,
    val insuCateNo: String?,
    val relatValuePoint: BigDecimal?,
    val insurePrice: BigDecimal,
    val qladCharge: BigDecimal,
    val stndPrice: BigDecimal,
    val lowestCharge: BigDecimal,
    val qladCd: String?,
    val relatValueQladPoint: BigDecimal,
    val outputInsuCd: String?,
    val totalQladCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)

data class StandardChargeUpdateRequest(
    val tstCd: String,
    val applyStartDt: LocalDate,
    val applyEndDt: LocalDate,
    val insuCd: String?,
    val insuCateNo: String?,
    val relatValuePoint: BigDecimal?,
    val insurePrice: BigDecimal,
    val qladCharge: BigDecimal,
    val stndPrice: BigDecimal,
    val lowestCharge: BigDecimal,
    val qladCd: String?,
    val relatValueQladPoint: BigDecimal,
    val outputInsuCd: String?,
    val totalQladCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)

data class StandardChargeResponse(
    val stndChargeId: String,
    val tstCd: String,
    val applyStartDt: LocalDate,
    val applyEndDt: LocalDate,
    val insuCd: String?,
    val insuCateNo: String?,
    val relatValuePoint: BigDecimal?,
    val insurePrice: BigDecimal,
    val qladCharge: BigDecimal,
    val stndPrice: BigDecimal,
    val lowestCharge: BigDecimal,
    val qladCd: String?,
    val relatValueQladPoint: BigDecimal,
    val outputInsuCd: String?,
    val totalQladCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal,
    val creator: String,
    val createDtime: LocalDateTime
)

// --- Test Item Specimen ---

data class TestItemSpecimenRegisterRequest(
    val tstCd: String,
    val spcmCd: String,
    val sortOrder: Int,
    val estlYn: Boolean,
    val takeQnty: String,
    val engTakeQnty: String,
    val useQnty: String,
    val engUseQnty: String,
    val strgMethod: String,
    val engStrgMethod: String,
    val spcmStbl: String?,
    val engSpcmStbl: String?,
    val takeMethod: String?,
    val engTakeMethod: String?,
    val spcmDesc: String,
    val engDesc: String?,
    val caution: String,
    val engCaution: String,
    val spcmCntnCd: String
)

data class TestItemSpecimenUpdateRequest(
    val sortOrder: Int,
    val estlYn: Boolean,
    val takeQnty: String,
    val engTakeQnty: String,
    val useQnty: String,
    val engUseQnty: String,
    val strgMethod: String,
    val engStrgMethod: String,
    val spcmStbl: String?,
    val engSpcmStbl: String?,
    val takeMethod: String?,
    val engTakeMethod: String?,
    val spcmDesc: String,
    val engDesc: String?,
    val caution: String,
    val engCaution: String,
    val spcmCntnCd: String,
    val updateReason: String?
)

data class TestItemSpecimenDetailResponse(
    val spcmId: String,
    val tstCd: String,
    val spcmCd: String,
    val spcmNm: String?,
    val spcmCateCd: String?,
    val sortOrder: Int,
    val estlYn: Boolean,
    val takeQnty: String,
    val engTakeQnty: String,
    val useQnty: String,
    val engUseQnty: String,
    val strgMethod: String,
    val engStrgMethod: String,
    val spcmStbl: String?,
    val engSpcmStbl: String?,
    val takeMethod: String?,
    val engTakeMethod: String?,
    val spcmDesc: String,
    val engDesc: String?,
    val caution: String,
    val engCaution: String,
    val spcmCntnCd: String,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String?,
    val updateDtime: LocalDateTime?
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

// --- Test Item Ref Item ---

data class TestItemRefItemRegisterRequest(
    val tstCd: String,
    val refCd: String,
    val estlYn: Boolean,
    val sortOrder: Int
)

data class TestItemRefItemUpdateRequest(
    val estlYn: Boolean,
    val sortOrder: Int
)

data class TestItemRefItemResponse(
    val refItemId: String,
    val tstCd: String,
    val refCd: String,
    val estlYn: Boolean,
    val sortOrder: Int,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String?,
    val updateDtime: LocalDateTime?
)

data class TestItemRefRequest(
    val refCateCd: String?,
    val tstCd: String
)

data class TestItemRefResponse(
    val refItemId: String,
    val tstCd: String,
    val refCd: String,
    val refCateCd: String?,
    val sortOrder: Int?,
    val refNm: String,
    val refEngNm: String?,
    val estlYn: Boolean,
    val refType: String?,
    val dataFormat: String?,
    val refMinVal: Int?,
    val refMaxVal: Int?,
)

data class TestItemRefDetailResponse(
    val refItemId: String,
    val refCateCd: String,
    val tstCd: String,
    val refCd: String,
    val refNm: String,
    val refType: String,
    val refSize: Int?,
    val sortOrder: Int?,
    val estlYn: Boolean,
    val dataFormat: String?,
    val refMinVal: Int?,
    val refMaxVal: Int?,
)

// --- Excel Gene Bulk Register ---

data class ExcelGeneRegisterCommand(
    @field:jakarta.validation.constraints.NotBlank
    val geneCd: String
)

data class ExcelGeneValidationError(
    val rowNumber: Int,
    val geneCd: String,
    val errorMessage: String
)

data class ExcelGeneValidationResponse(
    val isValid: Boolean,
    val totalCount: Int,
    val validCount: Int,
    val invalidCount: Int,
    val errors: List<ExcelGeneValidationError>
)

data class ExcelGeneRegisterBulkRequest(
    @field:jakarta.validation.constraints.NotBlank
    val tstCd: String,
    @field:jakarta.validation.constraints.NotEmpty
    val commands: List<ExcelGeneRegisterCommand>
)

// --- Gene ---

data class TestGeneRequest(
    val keyword: String?,
    val tstCd: String,
)

data class TestItemGeneListRequest(
    val tstCd: String,
    val keyword: String?,
)
data class TestGeneResponse (
   val geneCd: String,
   val geneNm: String,
   val sortOrder: Int,
   val creator: String,
   val createDtime: LocalDateTime,
   val updater: String?,
   val updateDtime: LocalDateTime?,
        )

// --- Test Item Gene ---

data class TestItemGeneRegisterRequest(
    val tstCd: String,
    val geneCd: String
)

data class TestItemGeneResponse(
    val itemGeneId: String,
    val tstCd: String,
    val geneCd: String,
    val creator: String,
    val createDtime: LocalDateTime,
    val geneNm: String?,
)

// --- Test Item Essential Doc ---

data class TestItemEssentialDocRegisterRequest(
    val tstCd: String,
    val docCd: String
)

data class TestItemEssentialDocUpdateRequest(
    val docCd: String
)

data class TestItemEssentialDocResponse(
    val itemEstlDocId: String,
    val tstCd: String,
    val docCd: String,
    val creator: String,
    val createDtime: LocalDateTime,
)

data class TestItemEssentialDocListResponse(
    val itemEstlDocId: String,
    val tstCd: String,
    val docCd: String,
    val docDivCd: String,
    val docNm: String
)

data class TestItemEssentialDocDetailResponse(
    val itemEstlDocId: String,
    val tstCd: String,
    val docCd: String,
    val docDivCd: String,
    val docNm: String,
    val docEngNm: String,
    val docFileId: String,
    val docEngFileId: String
)

// --- Test Item Basic History ---

data class TestItemLogsSearchParam(
    val tstCd: String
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

// --- Test Item Specimen History ---

data class TestItemSpecimenLogsSearchParam(
    val tstCd: String,
    val spcmCd: String
)

data class TestItemSpecimenLogsResponse(
    val spcmHstId: String,
    val hstDesc: String,
    val tstCd: String,
    val spcmCd: String,
    val editContents: String,
    val editBy: String,
    val editAt: LocalDateTime
)

// --- Batch Specimens by Test Codes ---

data class SpecimenSimple(
    val spcmCd: String,
    val spcmNm: String?
)

data class TestItemSpecimensResponse(
    val tstCd: String,
    val specimens: List<SpecimenSimple>
)

// --- Batch Ref Items by Test Codes ---

data class RefItemSimple(
    val refCd: String,
    val refNm: String
)

data class RefItemDetail(
    val refCd: String,
    val refNm: String,
    val refEngNm: String?,
    val estlYn: Boolean,
    val dataFormat: String?
)

data class TestItemRefItemsResponse(
    val tstCd: String,
    val refItems: List<RefItemSimple>
)

data class TestItemRefDetailItemsResponse(
    val tstCd: String,
    val refItems: List<RefItemDetail>
)

// --- Test Item Sub ---

data class TestItemSubRegisterRequest(
    val tstCd: String,
    val tstSubCd: String,
    val startDt: LocalDate,
    val endDt: LocalDate = LocalDate.of(9999, 12, 31),
    val useYn: Boolean = true,
    val tstSubNm: String,
    val tstSubAbbrNm: String,
    val tstSubEngNm: String,
    val tstSubEngAbbrNm: String,
    val tstSubIntNm: String? = null,
    val rstTypeShortYn: Boolean,
    val rstTypeLongYn: Boolean,
    val rstTypeFileYn: Boolean,
    val rstTypeUrlYn: Boolean,
    val refVal: String? = null,
    val engRefVal: String? = null
)

data class TestItemSubUpdateRequest(
    val startDt: LocalDate,
    val endDt: LocalDate,
    val useYn: Boolean,
    val tstSubNm: String,
    val tstSubAbbrNm: String,
    val tstSubEngNm: String,
    val tstSubEngAbbrNm: String,
    val tstSubIntNm: String? = null,
    val rstTypeShortYn: Boolean,
    val rstTypeLongYn: Boolean,
    val rstTypeFileYn: Boolean,
    val rstTypeUrlYn: Boolean,
    val refVal: String? = null,
    val engRefVal: String? = null
)

data class TestItemSubResponse(
    val itemSubId: String,
    val tstCd: String,
    val tstSubCd: String,
    val startDt: LocalDate,
    val endDt: LocalDate,
    val useYn: Boolean,
    val tstSubNm: String,
    val tstSubAbbrNm: String,
    val tstSubEngNm: String,
    val tstSubEngAbbrNm: String,
    val tstSubIntNm: String?,
    val rstTypeShortYn: Boolean,
    val rstTypeLongYn: Boolean,
    val rstTypeFileYn: Boolean,
    val rstTypeUrlYn: Boolean,
    val refVal: String?,
    val engRefVal: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

// --- Test Item AutoComplete ---

/**
 * 검사종목 자동완성 응답 DTO
 */
data class TestItemAutoCompleteResponse(
    val tstCd: String,       // 검사코드
    val tstNm: String,       // 검사명
    val tstAbbrNm: String?   // 검사약어명
)
