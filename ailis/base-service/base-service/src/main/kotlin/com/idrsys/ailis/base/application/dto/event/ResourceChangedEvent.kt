package com.idrsys.ailis.base.application.dto.event

import com.idrsys.event.kafka.producer.VersionDto

/**
 * 리소스(API 권한 규칙) 변경 이벤트 본문.
 *
 * 수신자(bo-gateway)는 이 본문을 신뢰하지 않고 "권한이 바뀌었다"는 신호로만 쓰고
 * 항상 DB 를 재조회한다. 따라서 필드는 추적/로그용 최소한만 담는다.
 */
data class ResourceChangedEvent(
    val resourceId: Long?,
    /** CREATED / UPDATED / DELETED */
    val action: String,
) : VersionDto {
    override fun getVersion(): String = "1.0"
}
