package com.idrsys.ailis.exgateway.application.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 신촌세브란스 연동용 의뢰 등록 DTO
 */
data class RequestCommandBySeverance(
    @JsonProperty("id")
    val id: String? = null,

    @JsonProperty("serial")
    val serial: String? = null,

    @JsonProperty("service")
    val service: String? = null,

    @JsonProperty("sample")
    val sample: SampleInfoBySeverance,

    @JsonProperty("extensions")
    val extensions: List<ExtensionValueBySeverance>? = null,

    @JsonProperty("request_at")
    val requestAt: LocalDateTime? = null,
)

data class SampleInfoBySeverance(
    @JsonProperty("patient")
    val patient: PatientInfoBySeverance,

    @JsonProperty("type")
    val type: String,

    @JsonProperty("age")
    val age: Int? = null,

    @JsonProperty("sampling")
    val sampling: LocalDate?
)

data class PatientInfoBySeverance(
    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("sex")
    val sex: String,

    @JsonProperty("name")
    val name: String,

    @JsonProperty("birth_year")
    val birthYear: Int? = null,

    @JsonProperty("birth_month")
    val birthMonth: Int? = null,

    @JsonProperty("birth_day")
    val birthDay: Int? = null,

    @JsonProperty("department")
    val department: String? = null,

    @JsonProperty("ward")
    val ward: String? = null,

    @JsonProperty("physician")
    val physician: String? = null
)

data class ExtensionValueBySeverance(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("value")
    val value: String
)
