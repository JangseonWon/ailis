package com.idrsys.ailis.exgateway.application.dto.request

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDate

/**
 * 의뢰 등록/수정 요청 DTO
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class RequestCommand(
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
    val createAt: String? = null,

    @JsonProperty("service")
    val service: String? = null,

    @JsonProperty("organization")
    val organization: OrganizationRef,

    @JsonProperty("patient")
    val patient: PatientInfo,

    @JsonProperty("sample")
    val sample: SampleInfo,

    @JsonProperty("extensions")
    val extensions: List<ExtensionValue>? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class OrganizationRef(
    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("employee_id")
    val employeeId: String? = null,

    @JsonProperty("employee_name")
    val employeeName: String? = null,

    @JsonProperty("employee_phone")
    val employeePhone: String? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class PatientInfo(
    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("name")
    val name: String,

    @JsonProperty("sex")
    val sex: String? = null,

    @JsonProperty("birth")
    val birth: LocalDate? = null,

    @JsonProperty("age")
    val age: Int? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class SampleInfo(
    @JsonProperty("count")
    val count: Int,

    @JsonProperty("sampling_on")
    val samplingOn: LocalDate? = null,

    @JsonProperty("type")
    val type: SampleTypeRef,

    @JsonProperty("retest")
    val retest: RetestInfo? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class SampleTypeRef(
    @JsonProperty("serial")
    val serial: String
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class RetestInfo(
    @JsonProperty("prev_sample_serial")
    val prevSampleSerial: String
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class ExtensionValue(
    @JsonProperty("code")
    val code: String,

    @JsonProperty("value")
    val value: String
)


/**
 * 의뢰 검색 요청 DTO
 */
data class RequestSearchParam(
    @JsonProperty("request_data_from")
    val requestDataFrom: LocalDate,

    @JsonProperty("request_data_to")
    val requestDataTo: LocalDate,

    @JsonProperty("sample")
    val sample: SampleSearchRef? = null,

    @JsonProperty("service")
    val service: ServiceSearchRef? = null,

    @JsonProperty("organization")
    val organization: OrganizationSearchRef? = null,

    @JsonProperty("patient")
    val patient: PatientSearchRef? = null
)

data class SampleSearchRef(
    @JsonProperty("serial")
    val serial: Long? = null
)

data class ServiceSearchRef(
    @JsonProperty("serial")
    val serial: String? = null
)

data class OrganizationSearchRef(
    @JsonProperty("serial")
    val serial: String? = null
)

data class PatientSearchRef(
    @JsonProperty("serial")
    val serial: String? = null,

    @JsonProperty("name")
    val name: String? = null
)
