package com.idrsys.ailis.exgateway.application.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDate
import java.time.LocalDateTime

data class RequestResponseBySeverance(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("serial")
    val serial: String?,

    @JsonProperty("sample")
    val sample: SampleInfoBySeverance,

    @JsonProperty("extensions")
    val extensions: List<ExtensionInfoBySeverance>? = null,
)

data class RequestSearchResponseBySeverance(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("serial")
    val serial: String?,

    @JsonProperty("sample")
    val sample: SampleInfoBySeverance,

    @JsonProperty("extensions")
    val extensions: List<ExtensionInfoBySeverance>? = null,

    @JsonProperty("request_at")
    val requestAt: LocalDateTime?,

    @JsonProperty("report_at")
    val reportAt: LocalDateTime?,

    @JsonProperty("complete_at")
    val completeAt: LocalDateTime?,

    @JsonProperty("pdf")
    val pdf: String?
)

data class SampleInfoBySeverance(
    @JsonProperty("serial")
    val serial: String?,

    @JsonProperty("patient")
    val patient: PatientInfoBySeverance,

    @JsonProperty("type")
    val type: String?,

    @JsonProperty("age")
    val age: Int?,

    @JsonProperty("sampling")
    val sampling: LocalDate?,

    @JsonProperty("id")
    val id: Long
)

data class PatientInfoBySeverance(
    @JsonProperty("serial")
    val serial: String?,

    @JsonProperty("sex")
    val sex: String?,

    @JsonProperty("name")
    val name: String?,

    @JsonProperty("birth_year")
    val birthYear: Int?,

    @JsonProperty("birth_month")
    val birthMonth: Int?,

    @JsonProperty("birth_day")
    val birthDay: Int?,

    @JsonProperty("department")
    val department: String?,

    @JsonProperty("ward")
    val ward: String?,

    @JsonProperty("physician")
    val physician: String?
)

data class ExtensionInfoBySeverance(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("value")
    val value: String
)

/**
 * 신촌세브란스/파트너 연동용 검사 서비스 응답 DTO (PDF 스펙: id/serial/name/sample_types/extensions)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class PartnerServiceResponse(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("name")
    val name: String? = null,

    @JsonProperty("sample_types")
    val sampleTypes: List<PartnerSampleTypeResponse> = emptyList(),

    @JsonProperty("extensions")
    val extensions: List<PartnerExtensionResponse>? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PartnerSampleTypeResponse(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("serial")
    val serial: String? = null,

    @JsonProperty("name")
    val name: String
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PartnerExtensionResponse(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("description")
    val description: String,

    @JsonProperty("required")
    val required: Boolean = false,

    @JsonProperty("regex")
    val regex: String? = null
)
