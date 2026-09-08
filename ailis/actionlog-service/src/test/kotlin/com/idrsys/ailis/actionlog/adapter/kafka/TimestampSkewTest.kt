package com.idrsys.ailis.actionlog.adapter.kafka

import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 이벤트 시각의 타임존 전제가 깨졌는지 감시하는 판정을 고정한다.
 *
 * `ActionLogEvent.timestamp`에는 타임존이 없어서 "발행자가 KST"라는 전제로 해석한다. 이 전제가 틀리면
 * 색인 시각이 9시간 어긋나는데, 색인 데이터를 들여다보기 전에는 알 수 없다. 그래서 소비 시점에 감시한다.
 */
class TimestampSkewTest {

    private val eventTime = LocalDateTime.parse("2026-08-03T14:30:00")

    /** 발행자가 KST라면 Kafka 레코드 시각도 같은 순간을 가리킨다. */
    private val publishedFromKst = eventTime.atZone(ZoneId.of("Asia/Seoul")).toInstant().toEpochMilli()

    @Test
    fun `발행자가 KST면 어긋나지 않는다`() {
        assertFalse(ActionLogEventSubscriber.isTimestampSkewed(publishedFromKst, eventTime))
    }

    @Test
    fun `발행 지연이 몇 초 있어도 어긋난 것으로 보지 않는다`() {
        val slightlyLater = publishedFromKst + 3_000
        assertFalse(ActionLogEventSubscriber.isTimestampSkewed(slightlyLater, eventTime))
    }

    @Test
    fun `발행자가 UTC였다면 9시간 어긋난 것으로 잡힌다`() {
        // bo-gateway가 UTC로 돌면 같은 순간을 "05:30"으로 적어 보낸다.
        // 그걸 KST로 해석하면 실제보다 9시간 이른 시각이 되므로 레코드 시각과 벌어진다.
        val utcWallClock = LocalDateTime.parse("2026-08-03T05:30:00")
        assertTrue(ActionLogEventSubscriber.isTimestampSkewed(publishedFromKst, utcWallClock))
    }

    @Test
    fun `컨슈머가 오래 밀려 있어도 판정에 영향을 주지 않는다`() {
        // now가 아니라 Kafka 레코드 시각과 비교하기 때문에, 며칠 뒤에 처리해도 결과가 같다.
        // now와 비교했다면 여기서 오탐이 났을 것이다.
        val eventZone = ActionLogEvent.EVENT_ZONE
        val longAgo = LocalDateTime.parse("2026-07-01T09:00:00")
        val publishedThen = longAgo.atZone(eventZone).toInstant().toEpochMilli()

        assertFalse(ActionLogEventSubscriber.isTimestampSkewed(publishedThen, longAgo))
    }
}
