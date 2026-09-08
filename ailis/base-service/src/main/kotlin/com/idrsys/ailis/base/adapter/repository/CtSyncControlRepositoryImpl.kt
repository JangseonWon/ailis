package com.idrsys.ailis.base.adapter.repository

import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class CtSyncControlRepositoryImpl(
    private val databaseClient: DatabaseClient
) {

    suspend fun isEnabled(tableName: String, syncGroup: String): Boolean {
        return databaseClient.sql(
            "SELECT enabled FROM base_scm.ct_sync_control WHERE table_name = :t AND sync_group = :sg"
        )
            .bind("t", tableName)
            .bind("sg", syncGroup)
            .map { row, _ -> row.get("enabled", Boolean::class.java) ?: false }
            .one()
            .awaitFirstOrNull() ?: false
    }
}
