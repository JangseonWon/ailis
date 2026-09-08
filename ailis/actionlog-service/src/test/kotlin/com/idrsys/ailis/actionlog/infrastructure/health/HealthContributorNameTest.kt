package com.idrsys.ailis.actionlog.infrastructure.health

import org.junit.jupiter.api.Test
import org.springframework.boot.actuate.health.HealthContributorNameFactory
import kotlin.test.assertEquals

/**
 * health 그룹 설정에 쓸 지시자 이름을 고정한다.
 *
 * k8s liveness probe는 `/actuator/health/liveness`를 보는데, 그 그룹에는 기본적으로 `livenessState`만
 * 들어간다. 우리 지시자를 넣으려면 app-config에서 이름으로 지정해야 하고, 그 이름이 틀리면
 * **오류 없이 그냥 빠진다**. 컨슈머가 죽어도 재기동되지 않는 상태가 조용히 만들어지므로 이름을 못박는다.
 */
class HealthContributorNameTest {

    @Test
    fun `빈 이름에서 지시자 이름이 도출된다`() {
        val derived = HealthContributorNameFactory.INSTANCE.apply(
            // @Component가 붙은 ActionLogConsumerHealthIndicator의 기본 빈 이름
            "actionLogConsumerHealthIndicator"
        )

        assertEquals(
            "actionLogConsumer", derived,
            "app-config의 management.endpoint.health.group.liveness.include 값이 이것과 같아야 한다",
        )
    }
}
