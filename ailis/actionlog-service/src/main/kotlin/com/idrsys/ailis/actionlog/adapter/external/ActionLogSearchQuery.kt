package com.idrsys.ailis.actionlog.adapter.external

import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchParam
import java.time.LocalTime

/**
 * 검색 조건을 ES `_search` 요청 본문으로 바꾼다.
 *
 * WebClient와 분리해 둔 이유는 조건 조합이 이 기능에서 가장 틀리기 쉬운 부분이고,
 * HTTP 없이 단위 테스트로 검증하기 위해서다.
 */
internal object ActionLogSearchQuery {

    /**
     * 부분일치는 `keyword` 서브필드에 wildcard로 건다.
     *
     * `text` 필드에 match를 쓰면 한글이 형태소/공백 단위로 쪼개져 "홍길"로 "홍길동"을 못 찾는다.
     * RDB 시절 `LIKE %값%`와 동작을 맞추려면 wildcard가 맞다. 정석은 ngram 분석기지만
     * 매핑을 바꿔야 하고 이 데이터 규모에서는 과하다.
     */
    private const val WILDCARD_ESCAPE_TARGETS = "\\*?"

    fun build(param: ActionLogSearchParam, page: Int, size: Int): Map<String, Any> {
        val filters = mutableListOf<Map<String, Any>>()

        param.userNm?.takeIf { it.isNotBlank() }?.let {
            filters += wildcard("user_nm.keyword", it)
        }
        param.programPath?.takeIf { it.isNotBlank() }?.let {
            filters += wildcard("program_path.keyword", it)
        }
        dateRange(param)?.let { filters += it }

        val query: Map<String, Any> =
            if (filters.isEmpty()) mapOf("match_all" to emptyMap<String, Any>())
            else mapOf("bool" to mapOf("filter" to filters))

        return mapOf(
            "query" to query,
            "from" to page.toLong() * size,
            "size" to size,
            // 화면 기본 정렬은 최신순. 같은 시각이 여러 건일 때 페이지 경계에서 문서가 중복되거나
            // 누락되지 않도록 _doc을 보조 정렬로 둔다.
            "sort" to listOf(
                mapOf("create_dtime" to mapOf("order" to "desc")),
                mapOf("_doc" to mapOf("order" to "asc")),
            ),
            // 기본값은 10000에서 잘린 근사치라 페이지네이션 총건수가 틀어진다.
            "track_total_hits" to true,
        )
    }

    /**
     * 종료일은 그날 23:59:59.999999999까지 포함한다(RDB 조회와 동일).
     * 시각에 타임존이 없으면 ES가 UTC로 해석하므로 색인 때와 같은 KST 오프셋을 명시한다.
     */
    private fun dateRange(param: ActionLogSearchParam): Map<String, Any>? {
        val bounds = mutableMapOf<String, Any>()
        param.startDate?.let {
            bounds["gte"] = it.atStartOfDay(ActionLogEvent.EVENT_ZONE).toOffsetDateTime().toString()
        }
        param.endDate?.let {
            bounds["lte"] = it.atTime(LocalTime.MAX).atZone(ActionLogEvent.EVENT_ZONE).toOffsetDateTime().toString()
        }
        if (bounds.isEmpty()) return null
        return mapOf("range" to mapOf("create_dtime" to bounds))
    }

    private fun wildcard(field: String, value: String): Map<String, Any> = mapOf(
        "wildcard" to mapOf(
            field to mapOf(
                "value" to "*${escape(value)}*",
                // RDB의 likeIgnoreCase와 동작을 맞춘다.
                "case_insensitive" to true,
            )
        )
    )

    /**
     * 사용자가 입력한 `*`나 `?`는 와일드카드가 아니라 그 글자 자체로 찾아야 한다.
     * 이스케이프하지 않으면 `*`만 입력했을 때 전체 문서를 훑는 질의가 된다.
     */
    internal fun escape(value: String): String = buildString {
        value.forEach { ch ->
            if (ch in WILDCARD_ESCAPE_TARGETS) append('\\')
            append(ch)
        }
    }
}
