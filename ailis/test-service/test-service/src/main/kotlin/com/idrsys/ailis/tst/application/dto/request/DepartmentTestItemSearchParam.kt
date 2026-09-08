package com.idrsys.ailis.tst.application.dto.request

data class DepartmentTestItemSearchParam(
    val deptCd: String,
    val tstLargeCateCd: String?,
    val tstMediumCateCd: String?,
    val tstCateCd: String?,
    val tstCateItemCd: String?,
    val keyword: String? = null,
)

data class UnspecifiedDepartmentTestItemSearchParam(
    val deptCd: String,
    val tstLargeCateCd: String?,
    val tstMediumCateCd: String?,
    val useYn: Boolean?,
    val keyword: String? = null
)
