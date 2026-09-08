package com.idrsys.ailis.actionlog.application.dto

/**
 * 파싱에 성공한 액션로그 이벤트와, 그 원본 Kafka 레코드의 위치 정보.
 *
 * partition/offset은 Kafka 메시지마다 영구히 고정되는 값이라 ES 문서 ID를 결정론적으로 만드는 데 쓰인다.
 * 재전달로 같은 메시지를 다시 처리해도 항상 같은 ID가 나오므로 중복 색인을 막을 수 있다.
 */
data class ActionLogRecord(
    val partition: Int,
    val offset: Long,
    val event: ActionLogEvent,
)
