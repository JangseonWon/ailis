package com.idrsys.ailis.exgateway.application.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.idrsys.ailis.exgateway.application.dto.inner.BaseDepartmentResponse
import com.idrsys.ailis.exgateway.application.dto.inner.CustResponse
import com.idrsys.ailis.exgateway.application.dto.inner.InnerOrganizationResponse
import java.time.LocalDateTime

/**
 * 거래처 응답 DTO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class OrganizationResponse(
    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("name")
    val name: String,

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

    @JsonProperty("type")
    val type: String? = null,

    @JsonProperty("create_at")
    val createAt: LocalDateTime
) {
    companion object {
        fun from(inner: CustResponse, dept: BaseDepartmentResponse?): OrganizationResponse {
            return OrganizationResponse(
                serial = inner.custCd,
                name = inner.custNm,
                registrationNumber = inner.bizrno,
                nursingNumber = inner.careInstNo,
                branchCode = dept?.bzoffiCd,
                branchName = dept?.deptNm,
                employeeId = inner.gcAcctPicId,
                employeeName = inner.gcAcctPicNm,
                employeePhone = inner.gcAcctPicTelno,
                createAt = inner.createDtime,
                type = inner.bzse
            )
        }

        fun from(inner: InnerOrganizationResponse): OrganizationResponse {
            return OrganizationResponse(
                serial = inner.serial,
                name = inner.name,
                registrationNumber = inner.registrationNumber,
                nursingNumber = inner.nursingNumber,
                branchCode = inner.branchCode,
                branchName = inner.branchName,
                employeeId = inner.employeeId,
                employeeName = inner.employeeName,
                employeePhone = inner.employeePhone,
                createAt = inner.createAt
            )
        }
    }
}
