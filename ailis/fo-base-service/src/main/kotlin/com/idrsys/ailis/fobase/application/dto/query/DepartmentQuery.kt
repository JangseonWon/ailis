package com.idrsys.ailis.fobase.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 부서유형 정보 Query DTO
 */
data class DeptTypeInfo(
    val deptTypeCd: String,
    val deptTypeNm: String
)

/**
 * Department with DeptType codes Query DTO
 * Repository에서 JOIN 결과를 담는 DTO
 */
data class DepartmentQuery(
    val deptCd: String,
    val upDeptCd: String?,
    val deptNm: String,
    val deptAbbrNm: String?,
    val deptEngNm: String?,
    val deptEngAbbrNm: String?,
    val deptLvl: Int,
    val sortOrder: Int,
    val deptheadId: String?,
    val deptTypes: List<String>,  // DeptType 코드 리스트 ["DT_SO", "DT_BC"]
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
    val branchBcd: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
