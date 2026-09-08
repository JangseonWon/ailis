package com.idrsys.ailis.base.application.dto.request.bzval

data class BzValSearchParam(
    val cateCd: String? = null,
    // 평탄화된 검색 필드 (최대 10개)
    val itemVal01: String? = null,
    val itemVal02: String? = null,
    val itemVal03: String? = null,
    val itemVal04: String? = null,
    val itemVal05: String? = null,
    val itemVal06: String? = null,
    val itemVal07: String? = null,
    val itemVal08: String? = null,
    val itemVal09: String? = null,
    val itemVal10: String? = null
) {
    // 검색 필드를 Map으로 변환하는 헬퍼 함수
    fun getFieldValuesMap(): Map<String, String?> {
        return mapOf(
            "itemVal01" to itemVal01,
            "itemVal02" to itemVal02,
            "itemVal03" to itemVal03,
            "itemVal04" to itemVal04,
            "itemVal05" to itemVal05,
            "itemVal06" to itemVal06,
            "itemVal07" to itemVal07,
            "itemVal08" to itemVal08,
            "itemVal09" to itemVal09,
            "itemVal10" to itemVal10
        ).filterValues { !it.isNullOrBlank() }
    }
}