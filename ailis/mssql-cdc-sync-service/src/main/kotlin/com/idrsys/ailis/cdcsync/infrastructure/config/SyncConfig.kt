package com.idrsys.ailis.cdcsync.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "sync")
class SyncConfig {
    val parallelPeriod: GroupConfig = GroupConfig()
    val preLaunch: GroupConfig = GroupConfig()

    class GroupConfig {
        var enabled: Boolean = true
    }
}
