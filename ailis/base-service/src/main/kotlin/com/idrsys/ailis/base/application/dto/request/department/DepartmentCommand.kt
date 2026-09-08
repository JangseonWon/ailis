package com.idrsys.ailis.base.application.dto.request.department


import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class DepartmentRegisterCommand(
    @field:NotBlank
    val deptCd: String,
    @field:NotBlank
    val deptNm: String,
    val upDeptCd: String?,
    val deptheadId: String?,
    @field:NotNull
    val deptLvl: Int,
    @field:NotNull
    val sortOrder: Int,
    @field:NotEmpty  // List는 NotEmpty 사용 (최소 1개 필수)
    val deptTypes: List<String> = emptyList(),  // 부서유형 코드 리스트 ["DT_SO", "DT_BC"]
    val deptAbbrNm: String?,
    val deptEngNm: String?,
    val deptEngAbbrNm: String?,
    val deptOpenDt: LocalDate?,
    val deptCloseDt: LocalDate?,
    @field:NotNull
    val useYn: Boolean,
    val telNo: String?,
    val faxNo: String?,
    val zipcd: String?,
    val addr1: String?,
    val addr2: String?,
    val bzoffiCd: String?,
    val barcodeStartNo: String?,
    val barcodeEndNo: String?
)

data class DepartmentUpdateCommand(
    val upDeptCd: String?,
    @field:NotBlank
    val deptNm: String,
    val deptAbbrNm: String?,
    val deptEngNm: String?,
    val deptEngAbbrNm: String?,
    @field:NotNull
    val deptLvl: Int,
    @field:NotNull
    val sortOrder: Int,
    val deptheadId: String?,
    @field:NotEmpty  // List는 NotEmpty 사용 (최소 1개 필수)
    val deptTypes: List<String> = emptyList(),  // 부서유형 코드 리스트 ["DT_SO", "DT_BC"]
    val locDivCd: String?,
    val deptOpenDt: LocalDate?,
    val deptCloseDt: LocalDate?,
    val telNo: String?,
    val faxNo: String?,
    val zipcd: String?,
    val addr1: String?,
    val addr2: String?,
    val bzse: String?,
    val bzoffiCd: String?,
    @field:NotNull
    val useYn: Boolean,
    val barcodeStartNo: String?,
    val barcodeEndNo: String?
)

data class DepartmentRegisterWrapper(
    val command: DepartmentRegisterCommand,
    val authId: String
)
