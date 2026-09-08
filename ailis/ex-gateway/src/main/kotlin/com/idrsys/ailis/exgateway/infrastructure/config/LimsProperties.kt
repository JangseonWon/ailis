package com.idrsys.ailis.exgateway.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "lims")
class LimsProperties {
    /** true 이면 모든 LIMS API 요청을 처리 없이 200 으로 반환 (데이터 저장/조회 skip) */
    var bypassMode: Boolean = false

    /** true 이면 상태 체크를 스킵하고 getStatus 시 RQST_S 를 반환 (ASIS 마이그레이션 기간용, 완료 후 false 전환) */
    var migrationMode: Boolean = false
}
