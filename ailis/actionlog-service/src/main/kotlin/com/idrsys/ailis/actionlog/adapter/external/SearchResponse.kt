package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchItem
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

/** ES `_search` 응답 중 우리가 쓰는 부분만. 나머지 필드는 무시한다. */
@JsonIgnoreProperties(ignoreUnknown = true)
data class SearchResponse(
    val hits: Hits,
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    data class Hits(
        val total: Total,
        val hits: List<Hit>,
    )

    @JsonIgnoreProperties(ignoreUnknown = true)
    data class Total(val value: Long)

    @JsonIgnoreProperties(ignoreUnknown = true)
    data class Hit(
        @JsonProperty("_id") val id: String,
        @JsonProperty("_source") val source: Source,
    )

    /** 필드명은 색인할 때 쓴 snake_case 그대로다(ActionLogDocument 참고). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    data class Source(
        @JsonProperty("create_dtime") val createDtime: String?,
        @JsonProperty("program_path") val programPath: String?,
        @JsonProperty("api_url") val apiUrl: String?,
        @JsonProperty("api_method") val apiMethod: String?,
        @JsonProperty("req_param") val reqParam: String?,
        @JsonProperty("access_ip_addr") val accessIpAddr: String?,
        @JsonProperty("creator") val creator: String?,
        @JsonProperty("user_nm") val userNm: String?,
        @JsonProperty("dept_cd") val deptCd: String?,
        @JsonProperty("dept_nm") val deptNm: String?,
    )

    fun toItems(): List<ActionLogSearchItem> = hits.hits.map { hit ->
        ActionLogSearchItem(
            actionLogId = hit.id,
            createDtime = parseCreateDtime(hit.source.createDtime),
            programPath = hit.source.programPath,
            apiUrl = hit.source.apiUrl,
            apiMethod = hit.source.apiMethod,
            reqParam = hit.source.reqParam,
            accessIpAddr = hit.source.accessIpAddr,
            userId = hit.source.creator,
            userNm = hit.source.userNm,
            deptCd = hit.source.deptCd,
            deptNm = hit.source.deptNm,
        )
    }

    companion object {
        /**
         * 색인된 값은 오프셋이 붙은 `2026-08-05T10:49:01.018+09:00` 형태다.
         * 화면은 오프셋 없는 로컬 시각을 그대로 잘라 쓰므로(`createDtime.replace('T',' ')`)
         * KST 기준 LocalDateTime으로 되돌려 준다.
         *
         * 오프셋이 없는 값은 과거에 다른 경로로 들어간 문서일 수 있어 그대로 파싱을 시도한다.
         */
        internal fun parseCreateDtime(raw: String?): LocalDateTime {
            requireNotNull(raw) { "create_dtime이 없는 문서가 조회되었습니다" }
            return try {
                OffsetDateTime.parse(raw).atZoneSameInstant(ActionLogEvent.EVENT_ZONE).toLocalDateTime()
            } catch (e: DateTimeParseException) {
                LocalDateTime.parse(raw)
            }
        }
    }
}
