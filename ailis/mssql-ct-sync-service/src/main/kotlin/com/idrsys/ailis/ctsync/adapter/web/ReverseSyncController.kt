package com.idrsys.ailis.ctsync.adapter.web

import com.idrsys.ailis.ctsync.application.reversesync.ReverseSyncService
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * SAP 전표 역마이그레이션 어드민 API.
 * Aris(PG) → ALIS(MSSQL) 방향으로 SAP 전표 정보를 역동기화.
 *
 * POST /admin/reverse-sync/demand-slips
 *   Body: { "startDt": "2026-08-01", "endDt": "2026-08-31" }
 *   → 200 { "type": "demand-slips", "startDt": "...", "endDt": "...", "total": 10, "updated": 8, "skipped": 2 }
 *
 * POST /admin/reverse-sync/collection-slips
 *   Body: { "startDt": "2026-08-01", "endDt": "2026-08-31" }
 *   → 200 { "type": "collection-slips", "startDt": "...", "endDt": "...", "total": 5, "updated": 5, "skipped": 0 }
 */
@RestController
@RequestMapping("/admin/reverse-sync")
class ReverseSyncController(
    private val reverseSyncService: ReverseSyncService,
    @Value("\${admin.token}") private val adminToken: String,
) {
    private val log = KotlinLogging.logger {}

    @PostMapping("/demand-slips")
    suspend fun reverseSyncDemandSlips(
        @RequestBody request: ReverseSyncRequest,
        @RequestHeader("Authorization") authorization: String?,
    ): ReverseSyncResponse {
        checkToken(authorization)
        val (startDt, endDt) = parseDateRange(request)

        log.info { "[reverse-sync/demand-slips] 요청: $startDt ~ $endDt" }
        val result = reverseSyncService.reverseSyncDemandSlips(startDt, endDt)

        return ReverseSyncResponse(
            type = "demand-slips",
            startDt = startDt.toString(),
            endDt = endDt.toString(),
            total = result.total,
            updated = result.updated,
            skipped = result.skipped,
        )
    }

    @PostMapping("/collection-slips")
    suspend fun reverseSyncCollectionSlips(
        @RequestBody request: ReverseSyncRequest,
        @RequestHeader("Authorization") authorization: String?,
    ): ReverseSyncResponse {
        checkToken(authorization)
        val (startDt, endDt) = parseDateRange(request)

        log.info { "[reverse-sync/collection-slips] 요청: $startDt ~ $endDt" }
        val result = reverseSyncService.reverseSyncCollectionSlips(startDt, endDt)

        return ReverseSyncResponse(
            type = "collection-slips",
            startDt = startDt.toString(),
            endDt = endDt.toString(),
            total = result.total,
            updated = result.updated,
            skipped = result.skipped,
        )
    }

    private fun checkToken(authorization: String?) {
        val token = authorization?.removePrefix("Bearer ")?.trim()
        if (token != adminToken) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token")
        }
    }

    private fun parseDateRange(request: ReverseSyncRequest): Pair<LocalDate, LocalDate> {
        try {
            val startDt = LocalDate.parse(request.startDt)
            val endDt = LocalDate.parse(request.endDt)
            if (startDt.isAfter(endDt)) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "startDt가 endDt보다 늦습니다")
            }
            return startDt to endDt
        } catch (e: DateTimeParseException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "날짜 형식 오류 (yyyy-MM-dd): ${e.message}")
        }
    }

    data class ReverseSyncRequest(
        val startDt: String,
        val endDt: String,
    )

    data class ReverseSyncResponse(
        val type: String,
        val startDt: String,
        val endDt: String,
        val total: Int,
        val updated: Int,
        val skipped: Int,
    )
}
