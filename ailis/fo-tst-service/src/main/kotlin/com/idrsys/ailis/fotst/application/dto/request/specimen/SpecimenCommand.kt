package com.idrsys.ailis.fotst.application.dto.request.specimen

data class TestItemSpecimenCreateCommand(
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
    val spcmStbl: String,
    val engSpcmStbl: String,
    val takeMethod: String,
    val engTakeMethod: String,
    val spcmDesc: String,
    val engDesc: String,
    val caution: String,
    val engCaution: String,
    val spcmCntnCd: String
)

data class TestItemSpecimenUpdateCommand(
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
