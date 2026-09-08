package com.idrsys.ailis.exgateway.application.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.idrsys.ailis.exgateway.application.dto.inner.InnerServiceResponse

/**
 * 검사 응답 DTO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ServiceResponse(
    @JsonProperty("code")
    val code: String,

    @JsonProperty("serial")
    val serial: String,

    @JsonProperty("name_kr")
    val nameKr: String? = null,

    @JsonProperty("name_en")
    val nameEn: String? = null,

    @JsonProperty("sample_types")
    val sampleTypes: List<SampleTypeResponse> = emptyList(),

    @JsonProperty("extensions")
    val extensions: List<ExtensionResponse>? = null
) {
    companion object {
        fun from(inner: InnerServiceResponse): ServiceResponse {
            return ServiceResponse(
                code = inner.code,
                serial = inner.serial,
                nameKr = inner.nameKr,
                nameEn = inner.nameEn,
                sampleTypes = inner.sampleTypes.map { SampleTypeResponse.from(it) },
                extensions = inner.extensions?.takeIf { it.isNotEmpty() }?.map { ExtensionResponse.from(it) }
            )
        }
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SampleTypeResponse(
    @JsonProperty("code")
    val code: String,

    @JsonProperty("serial")
    val serial: String? = null,

    @JsonProperty("name_kr")
    val nameKr: String,

    @JsonProperty("name_en")
    val nameEn: String? = null
) {
    companion object {
        fun from(inner: com.idrsys.ailis.exgateway.application.dto.inner.InnerSampleTypeResponse): SampleTypeResponse {
            return SampleTypeResponse(
                code = inner.code,
                serial = inner.serial,
                nameKr = inner.nameKr,
                nameEn = inner.nameEn
            )
        }
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ExtensionResponse(
    @JsonProperty("code")
    val code: String,

    @JsonProperty("name_kr")
    val nameKr: String,

    @JsonProperty("name_en")
    val nameEn: String? = null,

    @JsonProperty("is_required")
    val isRequired: Boolean = false,

    @JsonProperty("regex")
    val regex: String? = null
) {
    companion object {
        fun from(inner: com.idrsys.ailis.exgateway.application.dto.inner.InnerExtensionResponse): ExtensionResponse {
            return ExtensionResponse(
                code = inner.code,
                nameKr = inner.nameKr,
                nameEn = inner.nameEn,
                isRequired = inner.isRequired,
                regex = inner.regex
            )
        }
    }
}
