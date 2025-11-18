package com.idrsys.ailis.base.application.dto.request.department


import java.time.LocalDate

data class DepartmentRegisterCommand(
    val deptCd: String,
    val deptNm: String,
    val upDeptCd: String?,
    val deptheadId: String?,
    val deptLvl: Int,
    val sortOrder: Int,
    val deptTypeCd: String,
    val deptAbbrNm: String?,
    val deptEngNm: String?,
    val deptEngAbbrNm: String?,
    val deptOpenDt: LocalDate?,
    val deptCloseDt: LocalDate?,
    val useYn: Boolean,
    val telNo: String?,
    val faxNo: String?,
    val zipcd: String?,
    val addr1: String?,
    val addr2: String?,
    val bzoffiCd: String?
)

data class DepartmentUpdateCommand(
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
