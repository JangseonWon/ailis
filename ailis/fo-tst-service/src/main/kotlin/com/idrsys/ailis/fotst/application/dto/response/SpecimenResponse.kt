package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDateTime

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

data class SpecimenSimple(
    val spcmCd: String,
    val spcmNm: String?
)

data class TestItemSpecimensResponse(
    val tstCd: String,
    val specimens: List<SpecimenSimple>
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
