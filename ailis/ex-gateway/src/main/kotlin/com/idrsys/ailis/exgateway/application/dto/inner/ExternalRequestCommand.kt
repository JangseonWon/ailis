package com.idrsys.ailis.exgateway.application.dto.inner

import java.time.LocalDate
import java.time.LocalDateTime

data class SaveExternalRequestWrapper(
    val userId: String,
    val type: String,
    val rawRequest: Any?,
    val requestCommand: ExternalRequestCommand,
    val extensions: List<InnerRequestExtensions>? = emptyList()
)

data class ExternalRequestCommand(
    val apiReqStgId: String?,
    val directAcctCd: String?,
    val directAcctNm: String?,
    val custCd: String,
    val custNm: String?,
    val bizrno: String?,
    val careInstNo: String?,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val custTstReqNo: String,
    val custTstReqNoShort: String?,
    val patNm: String,
    val hospChartNo: String,
    val mediSbjtNm: String?,
    val sikRoom: String?,
    val drNm: String?,
    val memo: String?,
    val patGenderCd: String?,
    val patAge: Int?,
    val patBday: LocalDate?,
    val tstCd: String,
    val custTstCd: String,
    val spcmCd: String,
    val spcmTakeDt: LocalDate?,
    val registDtime: LocalDateTime?,
    val createDtime: LocalDateTime?,
    val rgstCd: String,
    val labsPrice: Long? = null,
    val genomePrice: Long? = null,
    val rawRequest: Any? = null
)

data class InnerRequestCommand(
    val id: String,
    val department: String? = null,
    val ward: String? = null,
    val physician: String? = null,
    val genomePrice: Long? = null,
    val labsPrice: Long? = null,
    val memo: String? = null,
    val createAt: LocalDateTime,
    val organization: InnerRequestOrganizationResponse,
    val patient: InnerRequestPatientResponse,
    val service: InnerRequestServiceResponse,
    val sample: InnerRequestSampleResponse,
    val extensions: List<InnerRequestExtensionResponse>? = null,

    // 건협, 세브란스, GCCL
    val requestAt: LocalDateTime? = null,
    val completeAt: LocalDateTime? = null,
    val reportAt: LocalDateTime? = null,
    val pdf: String? = null,
)

data class InnerRequestOrganizationResponse(
    val serial: String,
    val name: String? = null,
    val registrationNumber: String? = null,
    val nursingNumber: String? = null,
    val branchCode: String? = null,
    val branchName: String? = null,
    val employeeId: String? = null,
    val employeeName: String? = null,
    val employeePhone: String? = null,
    val createAt: LocalDateTime? = null
)

data class InnerRequestPatientResponse(
    val serial: String? = null,
    val name: String,
    val sex: String? = null,
    val birth: LocalDate? = null,
    val age: Int? = null
)

data class InnerRequestServiceResponse(
    val code: String,
    val serial: String,
    val nameKr: String? = null
)

data class InnerRequestSampleResponse(
    val serial: String,
    val count: Int?,
    val samplingOn: LocalDate? = null,
    val age: Int?,
    val type: RequestSampleTypeResponse? = null
)

data class RequestSampleTypeResponse(
    val code: String,
    val serial: String? = null
)

data class InnerRequestExtensionResponse(
    val code: String,
    val nameKr: String? = null,
    val nameEn: String? = null,
    val value: String? = null
)

data class InnerRequestExtensions(
    val refCd: String?,
    val refCont: String?
)

data class ExternalReportCommand(
    val completeAt: LocalDateTime? = null,
    val reportAt: LocalDateTime? = null,
    val pdf: String? = null,
)