package com.idrsys.ailis.fotst.application.dto.response

data class TestCategoryResponse(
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
