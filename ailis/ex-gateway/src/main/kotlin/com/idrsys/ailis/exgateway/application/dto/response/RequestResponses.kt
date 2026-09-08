package com.idrsys.ailis.exgateway.application.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.idrsys.ailis.exgateway.application.dto.inner.InnerOrganizationResponse
import com.idrsys.ailis.exgateway.application.dto.inner.InnerRequestCommand
import com.idrsys.ailis.exgateway.application.dto.request.RequestCommand
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 의뢰 응답 DTO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class RequestResponse(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("department")
    val department: String? = null,

    @JsonProperty("ward")
    val ward: String? = null,

    @JsonProperty("physician")
    val physician: String? = null,

    @JsonProperty("genome_price")
    val genomePrice: Long? = null,

    @JsonProperty("labs_price")
    val labsPrice: Long? = null,

    @JsonProperty("memo")
    val memo: String? = null,

    @JsonProperty("create_at")
    val createAt: LocalDateTime,

    @JsonProperty("organization")
    val organization: RequestOrganizationResponse,

    @JsonProperty("patient")
    val patient: RequestPatientResponse,

    @JsonProperty("service")
    val service: RequestServiceResponse,

    @JsonProperty("sample")
    val sample: RequestSampleResponse,

    @JsonProperty("extensions")
    val extensions: List<RequestExtensionResponse>? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class RequestOrganizationResponse(
    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("name")
    val name: String? = null,

    @JsonProperty("registration_number")
    val registrationNumber: String? = null,

    @JsonProperty("nursing_number")
    val nursingNumber: String? = null,

    @JsonProperty("branch_code")
    val branchCode: String? = null,

    @JsonProperty("branch_name")
    val branchName: String? = null,

    @JsonProperty("employee_id")
    val employeeId: String? = null,

    @JsonProperty("employee_name")
    val employeeName: String? = null,

    @JsonProperty("employee_phone")
    val employeePhone: String? = null,

    @JsonProperty("create_at")
    val createAt: LocalDateTime? = null
) {
    companion object {
        fun from(org: InnerOrganizationResponse, command: RequestCommand): RequestOrganizationResponse {
            return RequestOrganizationResponse(
                    serial = org.serial,
                    name = org.name,
                    registrationNumber = org.registrationNumber,
                    nursingNumber = org.nursingNumber,
                    branchCode = org.branchCode,
                    branchName = org.branchName,
                    employeeId = command.organization.employeeId,
                    employeeName = command.organization.employeeName,
                    employeePhone = command.organization.employeePhone,
                    createAt = org.createAt
                )
        }

        fun fromInner(org: InnerOrganizationResponse, command: InnerRequestCommand): RequestOrganizationResponse {
            return RequestOrganizationResponse(
                serial = org.serial,
                name = org.name,
                registrationNumber = org.registrationNumber,
                nursingNumber = org.nursingNumber,
                branchCode = org.branchCode,
                branchName = org.branchName,
                employeeId = command.organization.employeeId,
                employeeName = command.organization.employeeName,
                employeePhone = command.organization.employeePhone,
                createAt = org.createAt
            )
        }
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)
data class RequestPatientResponse(
    @JsonProperty("serial")
    val serial: String? = null,

    @JsonProperty("name")
    val name: String,

    @JsonProperty("sex")
    val sex: String? = null,

    @JsonProperty("birth")
    val birth: LocalDate? = null,

    @JsonProperty("age")
    val age: Int? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class RequestServiceResponse(
    @JsonProperty("code")
    val code: String,

    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("name_kr")
    val nameKr: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class RequestSampleResponse(
    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("count")
    val count: Int?,

    @JsonProperty("sampling_on")
    val samplingOn: LocalDate? = null,

)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class RequestExtensionResponse(
    @JsonProperty("code")
    val code: String,

    @JsonProperty("name_kr")
    val nameKr: String? = null,

    @JsonProperty("name_en")
    val nameEn: String? = null,

    @JsonProperty("value")
    val value: String? = null
)
