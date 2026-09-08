package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class RequestResponse(
    val id: String,
    val department: String? = null,
    val ward: String? = null,
    val physician: String? = null,
    val genomePrice: Long? = null,
    val labsPrice: Long? = null,
    val memo: String? = null,
    val createAt: LocalDateTime,
    val organization: RequestOrganizationResponse? = null,
    val patient: RequestPatientResponse,
    val service: RequestServiceResponse,
    val sample: RequestSampleResponse,
    val extensions: List<RequestExtensionResponse>? = null,

    // 건협, 세브란스, GCCL
    val requestAt: LocalDateTime? = null,
    val completeAt: LocalDateTime? = null,
    val reportAt: LocalDateTime? = null,
    val pdf: String? = null,
)

data class RequestOrganizationResponse(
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

data class RequestPatientResponse(
    val serial: String?,
    val name: String,
    val sex: String? = null,
    val birth: LocalDate? = null,
    val age: Int? = null
)

data class RequestServiceResponse(
    val code: String,
    val serial: String,
    val nameKr: String? = null
)

data class RequestSampleResponse(
    val serial: String?,
    val count: Int?,
    val samplingOn: LocalDate? = null,
    val age: Int?,
)

data class RequestExtensionResponse(
    val code: String,
    val nameKr: String? = null,
    val value: String? = null
)