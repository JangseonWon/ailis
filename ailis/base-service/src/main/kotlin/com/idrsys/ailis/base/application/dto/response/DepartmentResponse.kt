package com.idrsys.ailis.base.application.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate

data class DepartmentResponse(
    val deptCd: String,
    val deptNm: String,
    val upDeptCd: String?,
    val deptLvl: Int,
    val sortOrder: Int
)

data class DepartmentListResponse(
    val deptCd: String,
    val deptNm: String,
    val deptHeadNm: String?,
    val useYn: Boolean
)

data class DepartmentDetailResponse(
    val deptCd: String,
    val upDeptCd: String?,
    val deptNm: String,
    val deptAbbrNm: String?,
    val deptEngNm: String?,
    val deptEngAbbrNm: String?,
    val deptLvl: Int,
    val sortOrder: Int,
    val deptheadId: String?,
    val deptTypeCd: String,
    val locDivCd: String?,
    val deptOpenDt: LocalDate?,
    val deptCloseDt: LocalDate?,
    val telNo: String?,
    val faxNo: String?,
    val zipcd: String?,
    val addr1: String?,
    val addr2: String?,
    val bzoffiCd: String?,
    val useYn: Boolean
)

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class DepartmentTreeResponse(
    val deptCd: String,
    val deptNm: String,
    val useYn: Boolean,
    val sortOrder: Int,
    val deptLvl: Int,
    var children: List<DepartmentTreeResponse> = mutableListOf()
)
