package com.idrsys.ailis.exgateway.application.dto.request

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * 검사 검색 요청 DTO
 */
data class ServiceSearchRequest(
    @JsonProperty("code")
    val code: String? = null,

    @JsonProperty("serial")
    val serial: String? = null,

    @JsonProperty("name_kr")
    val nameKr: String? = null,

    @JsonProperty("name_en")
    val nameEn: String? = null
)
