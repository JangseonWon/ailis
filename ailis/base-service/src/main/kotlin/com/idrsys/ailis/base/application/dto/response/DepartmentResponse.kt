package com.idrsys.ailis.base.application.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate

/**
 * 부서유형 응답 DTO
 */
data class DeptTypeResponse(
    val deptTypeCd: String,
    val deptTypeNm: String
)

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
    val useYn: Boolean,
    val deptTypes: List<DeptTypeResponse>? = null,
    val branchBcd: String?,
    val upDeptCd: String?,
    val barcodeStartNo: String?,
    val barcodeEndNo: String?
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
    val deptTypes: List<DeptTypeResponse>? = null,
    val locDivCd: String?,
    val deptOpenDt: LocalDate?,
    val deptCloseDt: LocalDate?,
    val telNo: String?,
    val faxNo: String?,
    val zipcd: String?,
    val addr1: String?,
    val addr2: String?,
    val bzoffiCd: String?,
    val useYn: Boolean,
    val barcodeStartNo: String?,
    val barcodeEndNo: String?,
    val branchBcd: String?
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

data class DepartmentListSimpleResponse(
    val deptCd: String,
    val deptNm: String,
    val upDeptCd: String?,
    val deptLvl: Int,
    val sortOrder: Int,
    val branchBcd: String?
)

/**
 * 부서 자동완성 응답 DTO
 */
data class DeptAutoCompleteResponse(
    val deptCd: String,      // 부서코드
    val deptNm: String       // 부서명
)
