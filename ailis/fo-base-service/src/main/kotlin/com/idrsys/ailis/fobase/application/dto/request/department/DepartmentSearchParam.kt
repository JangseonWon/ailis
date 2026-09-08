package com.idrsys.ailis.fobase.application.dto.request.department

data class DepartmentSearchParam(
    val deptCd: String? = null,
    val deptNm: String? = null,
    val upDeptCd: String? = null,
    val deptTypeCd: String? = null,
)

data class DepartmentSimpleSearchParam(
    val deptCd: String? = null,
    val deptNm: String? = null,
    val deptLvls: List<Int> = emptyList(),
    val upDeptCd: String? = null,
    val deptTypeCd: String? = null,
)

data class DepartmentAutoSearchParam(
    val deptCd: String? = null,
    val deptNm: String? = null,
    val deptLvls: List<Int> = emptyList(),
    val upDeptCd: String? = null,
    val keyword: String? = null,
    val deptTypeCd: String? = null,
)