package com.idrsys.ailis.exgateway.application.dto.request

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * 거래처 등록/수정 요청 DTO
 */
data class OrganizationCommand(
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
    val type: String? = null
)

/**
 * 거래처 수정 요청 DTO (모든 필드 optional)
 */
data class OrganizationUpdateCommand(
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

    @JsonProperty("type")
    val type: String? = null
)

/**
 * 거래처 검색 요청 DTO
 */
data class OrganizationSearchParam(
    @JsonProperty("serial")
    val serial: String? = null,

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

    @JsonProperty("type")
    val type: String? = null
)
