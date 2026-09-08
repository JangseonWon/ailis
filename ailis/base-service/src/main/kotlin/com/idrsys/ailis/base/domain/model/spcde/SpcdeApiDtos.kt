package com.idrsys.ailis.base.domain.model.spcde

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls

@JsonIgnoreProperties(ignoreUnknown = true)
data class SpcdeResponse<T> @JsonCreator constructor(
    @JsonProperty("response") val response: SpcdeResponseContent<T>
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class SpcdeResponseContent<T> @JsonCreator constructor(
    @JsonProperty("header") val header: SpcdeDataHeader,
    @JsonProperty("body") val body: SpcdeDataBody<T>?
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class SpcdeDataHeader @JsonCreator constructor(
    @JsonProperty("resultCode") val resultCode: String,
    @JsonProperty("resultMsg") val resultMsg: String
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class SpcdeDataBody<T> @JsonCreator constructor(
    @JsonSetter(nulls = Nulls.AS_EMPTY)
    @JsonProperty("items") val items: SpcdeDataItems<T>?,
    @JsonProperty("numOfRows") val numOfRows: Int,
    @JsonProperty("pageNo") val pageNo: Int,
    @JsonProperty("totalCount") val totalCount: Int
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class SpcdeDataItems<T> @JsonCreator constructor(
    @JsonFormat(with = [JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY])
    @JsonSetter(nulls = Nulls.AS_EMPTY)
    @JsonProperty("item") val item: List<T> = emptyList()
)

/**
 * 한국천문연구원 특일정보(getRestDeInfo) 공휴일 항목
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class SpcdeHoliday @JsonCreator constructor(
    @JsonProperty("locdate") val locdate: Long,
    @JsonProperty("seq") val seq: Int?,
    @JsonProperty("dateKind") val dateKind: String?,
    @JsonProperty("isHoliday") val isHoliday: String,
    @JsonProperty("dateName") val dateName: String
)
