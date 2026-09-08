package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.TestCategoryInfo
import io.r2dbc.spi.Row

internal fun Row.toTestCategoryInfo(): TestCategoryInfo = TestCategoryInfo(
    tstCateId = get("tst_cate_id", String::class.java)!!,
    tstLargeCateCd = get("tst_large_cate_cd", String::class.java)!!,
    tstMediumCateCd = get("tst_medium_cate_cd", String::class.java)!!,
    cateNm = get("cate_nm", String::class.java)!!,
    cateAbbrNm = get("cate_abbr_nm", String::class.java) ?: "",
    cateEngNm = get("cate_eng_nm", String::class.java) ?: "",
    cateEngAbbrNm = get("cate_eng_abbr_nm", String::class.java) ?: "",
    useYn = get("use_yn", Boolean::class.java)!!,
    sortOrder = get("sort_order", Int::class.java)!!
)
