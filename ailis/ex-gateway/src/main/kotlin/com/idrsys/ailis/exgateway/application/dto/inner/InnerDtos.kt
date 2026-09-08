package com.idrsys.ailis.exgateway.application.dto.inner

import java.time.LocalDate
import java.time.LocalDateTime

// ============================================
// Service (검사) Inner DTOs
// ============================================
data class InnerServiceSearchParam(
    val userId: String,
    val code: String? = null,
    val serial: String? = null,
    val nameKr: String? = null,
    val nameEn: String? = null
)

data class InnerServiceResponse(
    val code: String,
    val serial: String,
    val nameKr: String? = null,
    val nameEn: String? = null,
    val sampleTypes: List<InnerSampleTypeResponse> = emptyList(),
    val extensions: List<InnerExtensionResponse>?
)

data class InnerSampleTypeResponse(
    val code: String,
    val serial: String? = null,
    val nameKr: String,
    val nameEn: String? = null
)

data class InnerExtensionResponse(
    val code: String,
    val nameKr: String,
    val nameEn: String? = null,
    val isRequired: Boolean = false,
    val regex: String? = null
)

// ============================================
// Request (의뢰) Inner DTOs
// ============================================
data class InnerRequestCreateCommand(
    val labsServiceSerial: String,
    val labsSampleSerial: Long,
    val department: String? = null,
    val ward: String? = null,
    val physician: String? = null,
    val genomePrice: Long? = null,
    val labsPrice: Long? = null,
    val memo: String? = null,
    val organizationSerial: String,
    val patient: InnerPatientInfo,
    val sample: InnerSampleInfo,
    val extensions: List<InnerExtensionValue> = emptyList()
)

data class InnerRequestUpdateCommand(
    val department: String? = null,
    val ward: String? = null,
    val physician: String? = null,
    val genomePrice: Long? = null,
    val labsPrice: Long? = null,
    val memo: String? = null,
    val organizationSerial: String,
    val patient: InnerPatientInfo,
    val sample: InnerSampleInfo,
    val extensions: List<InnerExtensionValue> = emptyList()
)

data class InnerRequestSearchParam(
    val requestDataFrom: LocalDate,
    val requestDataTo: LocalDate,
    val sample: SampleSearch? = null,
    val service: ServiceSearch? = null,
    val organization: OrganizationSearch? = null,
    val patient: PatientSearch? = null,
    val custCd: String? = null,
)

data class SampleSearch(
    val serial: String? = null // 의료재단 검체 식별자
)

data class ServiceSearch(
    val serial: String? = null // 의료재단 검사 식별자
)

data class OrganizationSearch(
    val serial: String? = null // 의료재단 기관 식별자
)

data class PatientSearch(
    val serial: String? = null, // 거래처 수진자 식별자
    val name: String? = null    // 수진자명
)

data class InnerPatientInfo(
    val serial: String,
    val name: String,
    val sex: String? = null,
    val birth: LocalDate? = null,
    val age: Int? = null
)

data class InnerSampleInfo(
    val serial: Long? = null,
    val count: Int,
    val samplingOn: LocalDate,
    val typeSerial: String
)

data class InnerExtensionValue(
    val code: String,
    val value: String
)

data class InnerRequestResponse(
    val id: String,
    val department: String? = null,
    val ward: String? = null,
    val physician: String? = null,
    val genomePrice: Long? = null,
    val labsPrice: Long? = null,
    val memo: String? = null,
    val createAt: LocalDateTime,
    val organizationSerial: String,
    val patient: InnerPatientInfo,
    val serviceCode: String,
    val serviceSerial: String,
    val serviceNameKr: String? = null,
    val sampleSerial: Long,
    val sampleCount: Int,
    val samplingOn: LocalDate? = null,
    val sampleTypeCode: String? = null,
    val sampleTypeSerial: String,
    val extensions: List<InnerExtensionValueResponse> = emptyList()
)

data class InnerExtensionValueResponse(
    val code: String,
    val nameKr: String? = null,
    val nameEn: String? = null,
    val value: String
)

// ============================================
// Organization (거래처) Inner DTOs
// ============================================
data class InnerOrganizationCreateCommand(
    val serial: String,
    val name: String,
    val registrationNumber: String? = null,
    val nursingNumber: String? = null,
    val branchCode: String? = null,
    val branchName: String? = null,
    val employeeId: String? = null,
    val employeeName: String? = null,
    val employeePhone: String? = null,
    val type: String? = null,
    val create: String
)

data class InnerOrganizationUpdateCommand(
    val name: String? = null,
    val registrationNumber: String? = null,
    val nursingNumber: String? = null,
    val branchCode: String? = null,
    val branchName: String? = null,
    val employeeId: String? = null,
    val employeeName: String? = null,
    val employeePhone: String? = null,
    val type: String? = null
)

data class InnerOrganizationSearchParam(
    val directAcctCd: String,
    val serial: String? = null,
    val name: String? = null,
    val registrationNumber: String? = null,
    val nursingNumber: String? = null,
    val branchCode: String? = null,
    val branchName: String? = null,
    val employeeId: String? = null,
    val employeeName: String? = null,
    val employeePhone: String? = null,
    val type: String? = null
)

data class InnerOrganizationResponse(
    val serial: String,
    val name: String,
    val registrationNumber: String? = null,
    val nursingNumber: String? = null,
    val branchCode: String? = null,
    var branchName: String? = null,
    val employeeId: String? = null,
    val employeeName: String? = null,
    val employeePhone: String? = null,
    val createAt: LocalDateTime
)

// ============================================
// Auth Key Validation Inner DTOs
// ============================================
data class InnerAuthKeyValidateRequest(
    val extnAuthKey: String
)

data class InnerAuthKeyValidateResponse(
    val custMstId: String,
    val custCd: String,
    val custNm: String,
    val custStatCd: String,
    val reqPossYn: Boolean
)
