package com.idrsys.ailis.cdcsync.application.sync

import com.idrsys.ailis.cdcsync.infrastructure.config.SyncConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component

@Component
class TableSyncRegistry(
    handlers: List<TableSyncHandler>,
    syncConfig: SyncConfig
) {
    private val log = KotlinLogging.logger {}

    private val registry: Map<String, List<TableSyncHandler>> = handlers
        .filter { handler ->
            when (handler.group) {
                SyncGroup.PARALLEL_PERIOD -> syncConfig.parallelPeriod.enabled
                SyncGroup.PRE_LAUNCH      -> syncConfig.preLaunch.enabled
            }
        }
        .groupBy { it.topic }
        .also { log.info { "Registered sync handlers: ${it.keys}" } }

    fun find(topic: String): List<TableSyncHandler>? = registry[topic]
}
