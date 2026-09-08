package com.idrsys.ailis.ctsync.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "sync")
class SyncConfig {
    var pollingIntervalMs: Long = 30000

    /**
     * MSSQL Change Tracking 보존 기간 (시간 단위).
     * MSSQL CT retention 설정과 반드시 일치시켜야 함.
     * 기본값 768h = 32일 (운영 DB 설정 기준).
     *
     * 용도:
     *   - 기동 시 로그 출력 → 운영자가 안전 윈도우 확인
     *   - #8 leading alert 임계값 계산 기준 (retention × 0.5)
     */
    var changeTrackingRetentionHours: Long = 768

    /** 버전 윈도우 청크 크기 — 한 번에 (fromVersion, fromVersion + step] 범위만 fetch */
    var chunkVersionStep: Long = 10_000
}
