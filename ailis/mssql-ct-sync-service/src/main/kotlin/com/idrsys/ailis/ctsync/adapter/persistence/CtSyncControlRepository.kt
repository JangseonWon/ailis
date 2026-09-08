package com.idrsys.ailis.ctsync.adapter.persistence

import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Component
import java.time.OffsetDateTime

data class CtSyncControl(
    val tableName: String,
    val syncGroup: String,
    val enabled: Boolean,
    val lastSyncVersion: Long?,
    val lastSyncAt: OffsetDateTime?,
    val baselineVersion: Long?,
    val baselineAt: OffsetDateTime?,
    val baselineRowCnt: Long?,
    val lastError: String?
)

@Component
class CtSyncControlRepository(
    @Qualifier("PG_DB_CLIENT") private val db: DatabaseClient
) {

    suspend fun findAll(): List<CtSyncControl> =
        db.sql("SELECT * FROM base_scm.ct_sync_control ORDER BY table_name")
            .map { row, _ -> row.toCtSyncControl() }
            .all()
            .collectList()
            .awaitSingleOrNull() ?: emptyList()

    suspend fun findAllEnabled(): List<CtSyncControl> =
        db.sql("SELECT * FROM base_scm.ct_sync_control WHERE enabled = true ORDER BY table_name")
            .map { row, _ -> row.toCtSyncControl() }
            .all()
            .collectList()
            .awaitSingleOrNull() ?: emptyList()

    suspend fun findByTableName(tableName: String): CtSyncControl? =
        db.sql("SELECT * FROM base_scm.ct_sync_control WHERE table_name = :t")
            .bind("t", tableName)
            .map { row, _ -> row.toCtSyncControl() }
            .one()
            .awaitSingleOrNull()

    suspend fun findByTableNameAndSyncGroup(tableName: String, syncGroup: String): CtSyncControl? =
        db.sql("SELECT * FROM base_scm.ct_sync_control WHERE table_name = :t AND sync_group = :sg")
            .bind("t", tableName)
            .bind("sg", syncGroup)
            .map { row, _ -> row.toCtSyncControl() }
            .one()
            .awaitSingleOrNull()

    suspend fun updateLastSync(tableName: String, syncGroup: String, version: Long) {
        db.sql("""
            UPDATE base_scm.ct_sync_control
            SET last_sync_version = :v, last_sync_at = now(), last_error = NULL, updated_at = now()
            WHERE table_name = :t AND sync_group = :sg
        """.trimIndent())
            .bind("v", version)
            .bind("t", tableName)
            .bind("sg", syncGroup)
            .fetch().rowsUpdated().awaitSingleOrNull()
    }

    suspend fun markError(tableName: String, syncGroup: String, error: String?) {
        db.sql("""
            UPDATE base_scm.ct_sync_control
            SET last_error = :e, updated_at = now()
            WHERE table_name = :t AND sync_group = :sg
        """.trimIndent())
            .bind("e", error ?: "unknown error")
            .bind("t", tableName)
            .bind("sg", syncGroup)
            .fetch().rowsUpdated().awaitSingleOrNull()
    }

    suspend fun clearError(tableName: String, syncGroup: String) {
        db.sql("""
            UPDATE base_scm.ct_sync_control
            SET last_error = NULL, updated_at = now()
            WHERE table_name = :t AND sync_group = :sg
        """.trimIndent())
            .bind("t", tableName)
            .bind("sg", syncGroup)
            .fetch().rowsUpdated().awaitSingleOrNull()
    }

    suspend fun disable(tableName: String, syncGroup: String) {
        db.sql("""
            UPDATE base_scm.ct_sync_control
            SET enabled = false, updated_at = now()
            WHERE table_name = :t AND sync_group = :sg
        """.trimIndent())
            .bind("t", tableName)
            .bind("sg", syncGroup)
            .fetch().rowsUpdated().awaitSingleOrNull()
    }

    suspend fun setBaseline(tableName: String, version: Long, rowCnt: Long) {
        db.sql("""
            UPDATE base_scm.ct_sync_control
            SET baseline_version  = :v,
                baseline_at       = now(),
                baseline_row_cnt  = :cnt,
                last_sync_version = :v,
                last_sync_at      = now(),
                enabled           = true,
                last_error        = NULL,
                updated_at        = now()
            WHERE table_name = :t
        """.trimIndent())
            .bind("v", version)
            .bind("cnt", rowCnt)
            .bind("t", tableName)
            .fetch().rowsUpdated().awaitSingleOrNull()
    }

    private fun io.r2dbc.spi.Row.toCtSyncControl() = CtSyncControl(
        tableName       = get("table_name", String::class.java)!!,
        syncGroup       = get("sync_group", String::class.java)!!,
        enabled         = get("enabled", Boolean::class.java) ?: false,
        lastSyncVersion = get("last_sync_version", java.lang.Long::class.java)?.toLong(),
        lastSyncAt      = get("last_sync_at", OffsetDateTime::class.java),
        baselineVersion = get("baseline_version", java.lang.Long::class.java)?.toLong(),
        baselineAt      = get("baseline_at", OffsetDateTime::class.java),
        baselineRowCnt  = get("baseline_row_cnt", java.lang.Long::class.java)?.toLong(),
        lastError       = get("last_error", String::class.java)
    )
}
