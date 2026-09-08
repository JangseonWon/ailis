package com.idrsys.ailis.actionlog.application.dto

/**
 * 사용자/부서 정보까지 채워진, ES에 색인하기 직전 상태의 액션로그.
 *
 * 기존 RDB 조회는 매번 cco_user/cco_dept를 조인해 최신 부서를 보여줬지만,
 * ES는 조인이 없으므로 적재 시점의 값을 문서 안에 그대로 박아둔다(비정규화).
 */
data class EnrichedActionLog(
    val partition: Int,
    val offset: Long,
    val event: ActionLogEvent,
    val userNm: String,
    val deptCd: String?,
    val deptNm: String?,
) {
    /**
     * ES 문서 ID. Kafka 메시지의 partition/offset은 영구히 고정되므로 몇 번을 재처리해도 같은 값이 나온다.
     * 색인 성공 후 ack 전에 재시작되어 메시지가 재전달돼도, 같은 ID라 409가 떠서 중복 문서가 생기지 않는다.
     */
    val documentId: String get() = "$partition-$offset"
}
