package com.idrsys.ailis.fotst.application.dto.query

data class TestCategoryInfo(
    val tstCateId: String,
    val tstLargeCateCd: String,
    val tstMediumCateCd: String,
    val cateNm: String,
    val cateAbbrNm: String,
    val cateEngNm: String,
    val cateEngAbbrNm: String,
    val useYn: Boolean,
    val sortOrder: Int
)
