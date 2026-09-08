package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * ES `_bulk` 응답 중 우리가 보는 부분만.
 *
 * bulk는 문서 일부가 실패해도 HTTP 200으로 응답하므로, items의 문서별 status를 반드시 확인해야 한다.
 */
data class BulkResponse(
    val errors: Boolean = false,
    val items: List<Item> = emptyList(),
) {
    data class Item(
        val create: Result? = null,
    )

    data class Result(
        @JsonProperty("_id") val id: String? = null,
        val status: Int = 0,
        val error: Error? = null,
    )

    data class Error(
        val type: String? = null,
        val reason: String? = null,
    )
}
