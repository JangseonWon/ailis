package com.idrsys.ailis.ctsync.application.reversesync

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.withContext
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class ReverseSyncService(
    @Qualifier("PG_DB_CLIENT") private val pgClient: DatabaseClient,
    @Qualifier("MSSQL_JDBC") private val mssqlJdbc: JdbcTemplate,
) {
    private val log = KotlinLogging.logger {}

    /**
     * 청구 매출전표 역마이그레이션
     * PG sbl_demand (slstmt_no IS NOT NULL) → MSSQL ProgCompDemand
     */
    suspend fun reverseSyncDemandSlips(startDt: LocalDate, endDt: LocalDate): ReverseSyncResult {
        val demands = pgClient.sql(
            """
            SELECT demand_id, slstmt_no, slstmt_send_dt, slstmt_send_emp_no
            FROM sales_scm.sbl_demand
            WHERE demand_dt >= :startDt AND demand_dt <= :endDt
              AND slstmt_no IS NOT NULL
            """.trimIndent()
        )
            .bind("startDt", startDt)
            .bind("endDt", endDt)
            .fetch().all()
            .collectList()
            .awaitSingle()

        if (demands.isEmpty()) {
            log.info { "[reverse-sync/demand] $startDt ~ $endDt: 대상 없음" }
            return ReverseSyncResult(total = 0, updated = 0, skipped = 0)
        }

        log.info { "[reverse-sync/demand] $startDt ~ $endDt: ${demands.size}건 대상" }

        var updated = 0
        var skipped = 0

        withContext(Dispatchers.IO) {
            for (demand in demands) {
                val demandId = demand["demand_id"] as? String ?: continue
                val slstmtNo = demand["slstmt_no"] as? String ?: continue
                // PG date → MSSQL datetime: LocalDate → LocalDateTime 변환 필요
                val slstmtSendDt = (demand["slstmt_send_dt"] as? LocalDate)?.atStartOfDay()
                val slstmtSendEmpNo = demand["slstmt_send_emp_no"] as? String

                val rows = mssqlJdbc.update(
                    """
                    UPDATE dbo.ProgCompDemand
                    SET SalesStatementCode = ?,
                        SalesStatementEditTime = ?,
                        SalesStatementMemberID = ?
                    WHERE CompDemandID = ?
                      AND (SalesStatementCode IS NULL OR SalesStatementCode != ?)
                    """.trimIndent(),
                    slstmtNo,
                    slstmtSendDt,
                    slstmtSendEmpNo,
                    demandId,
                    slstmtNo,
                )

                if (rows > 0) updated++ else skipped++
            }
        }

        log.info { "[reverse-sync/demand] 완료: updated=$updated, skipped=$skipped" }
        return ReverseSyncResult(total = demands.size, updated = updated, skipped = skipped)
    }

    /**
     * 수금 전표 역마이그레이션
     * PG sbl_colbill (send_yn = true) → MSSQL ProgMoneyAccount
     */
    suspend fun reverseSyncCollectionSlips(startDt: LocalDate, endDt: LocalDate): ReverseSyncResult {
        val colbills = pgClient.sql(
            """
            SELECT colbill_id, sales_slstmt_no
            FROM sales_scm.sbl_colbill
            WHERE colbill_dt >= :startDt AND colbill_dt <= :endDt
              AND send_yn = true
            """.trimIndent()
        )
            .bind("startDt", startDt)
            .bind("endDt", endDt)
            .fetch().all()
            .collectList()
            .awaitSingle()

        if (colbills.isEmpty()) {
            log.info { "[reverse-sync/collection] $startDt ~ $endDt: 대상 없음" }
            return ReverseSyncResult(total = 0, updated = 0, skipped = 0)
        }

        log.info { "[reverse-sync/collection] $startDt ~ $endDt: ${colbills.size}건 대상" }

        var updated = 0
        var skipped = 0

        withContext(Dispatchers.IO) {
            for (colbill in colbills) {
                val colbillId = colbill["colbill_id"] as? String ?: continue
                val salesSlstmtNo = colbill["sales_slstmt_no"] as? String ?: continue

                val rows = mssqlJdbc.update(
                    """
                    UPDATE dbo.ProgMoneyAccount
                    SET SystemAccountDocNumber = ?,
                        IsSystemSend = 1
                    WHERE MoneyAccountID = ?
                      AND (IsSystemSend IS NULL OR IsSystemSend = 0)
                    """.trimIndent(),
                    salesSlstmtNo,
                    colbillId,
                )

                if (rows > 0) updated++ else skipped++
            }
        }

        log.info { "[reverse-sync/collection] 완료: updated=$updated, skipped=$skipped" }
        return ReverseSyncResult(total = colbills.size, updated = updated, skipped = skipped)
    }

    data class ReverseSyncResult(
        val total: Int,
        val updated: Int,
        val skipped: Int,
    )
}
