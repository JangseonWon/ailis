package com.idrsys.ailis.ctsync.application.poller

import com.idrsys.ailis.ctsync.adapter.persistence.CtSyncControl
import com.idrsys.ailis.ctsync.adapter.persistence.CtSyncControlRepository
import com.idrsys.ailis.ctsync.application.sync.TableSyncRegistry
import com.idrsys.ailis.ctsync.infrastructure.config.SyncConfig
import com.idrsys.ailis.ctsync.infrastructure.transform.toRow
import com.microsoft.sqlserver.jdbc.ISQLServerConnection
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.annotation.PostConstruct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.sql.Connection
import java.time.OffsetDateTime

/**
 * MSSQL Change Tracking 폴러.
 *
 * 동작 흐름 (fixedDelay → 이전 사이클 완료 후 대기, 겹침 없음):
 *   1. CHANGE_TRACKING_CURRENT_VERSION() 캡처
 *   2. enabled=true 테이블을 tableName으로 그룹핑 → 테이블당 CHANGETABLE 1회 (dedup)
 *   3. CHANGE_TRACKING_MIN_VALID_VERSION 체크 (null → CT 비활성화, < lastVersion → re-baseline)
 *   4. 버전 윈도우 청크 루프 (step = chunkVersionStep):
 *      - Stage 1: CT 내부 테이블만 조회 (SYS_CHANGE_OPERATION + PK) — LEFT JOIN 없음, 가볍고 예측 가능
 *      - Stage 2: I/U의 PK 목록을 배치로 원본 테이블 PK seek — CAST로 타입 매칭, 개별 쿼리가 짧음
 *      - Stage1↔2 레이스(삭제된 행): 스킵, 다음 DELETE 이벤트로 수렴
 *      - ORDER_CATEGORY 테이블: 배치 카테고리 조회 → 그룹별 분배
 *      - applyGroupedInTransaction: 전 그룹 changes + watermarks 단일 PG 트랜잭션
 *   5. 청크 중간 실패 시: 루프 중단, 마지막 성공 청크까지 워터마크 유지
 *   6. 예외 → last_error 마킹, 다음 사이클 재시도
 */
@Component
class CtPoller(
    private val registry: TableSyncRegistry,
    private val controlRepo: CtSyncControlRepository,
    private val applyService: CtApplyService,
    private val syncConfig: SyncConfig,
    private val categoryResolver: OrderCategoryResolver,
    @Qualifier("MSSQL_JDBC") private val mssqlJdbc: JdbcTemplate,
) {
    private val log = KotlinLogging.logger {}

    /** MSSQL PK 컬럼 타입 메타데이터 — Stage 2 VALUES JOIN의 CAST 표현식 생성용 */
    data class PkColumnMeta(
        val columnName: String,
        val dataType: String,
        val charMaxLength: Int?,
        val numericPrecision: Int?,
        val numericScale: Int?
    ) {
        val castExpression: String
            get() = when (dataType.lowercase()) {
                "varchar" -> "CAST(? AS VARCHAR(${if (charMaxLength == null || charMaxLength < 0) "MAX" else charMaxLength}))"
                "nvarchar" -> "CAST(? AS NVARCHAR(${if (charMaxLength == null || charMaxLength < 0) "MAX" else charMaxLength}))"
                "char" -> "CAST(? AS CHAR(${charMaxLength ?: 10}))"
                "nchar" -> "CAST(? AS NCHAR(${charMaxLength ?: 10}))"
                "decimal", "numeric" -> "CAST(? AS DECIMAL(${numericPrecision ?: 18}, ${numericScale ?: 0}))"
                else -> "CAST(? AS ${dataType.uppercase()})"
            }
    }

    /** Stage 1 결과: CT 변경 키 (operation + PK 값) */
    private data class CtChangeKey(
        val op: String,
        val pks: Map<String, Any?>
    )

    /** 테이블별 PK 컬럼 타입 캐시 — 기동 시 INFORMATION_SCHEMA에서 로드 */
    private val pkTypeCache = mutableMapOf<String, List<PkColumnMeta>>()

    companion object {
        /** 전체 폴 사이클 타임아웃 — 청크별 워터마크 커밋 덕분에 타임아웃 시에도 진행분 보존 */
        private const val POLL_TIMEOUT_MS = 30 * 60 * 1000L  // 30분
        /** SQL Server 쿼리당 파라미터 상한 (2100이지만 여유분 확보) */
        private const val MSSQL_MAX_PARAMS = 2000
        /** MSSQL 개별 쿼리 타임아웃 (초) — 무한 대기 방지 */
        private const val MSSQL_QUERY_TIMEOUT_SEC = 120
    }

    // ─────────────── Lifecycle ───────────────

    /** PK 타입 캐시 로드 완료 플래그 — lazy 로딩으로 기동 시 MSSQL 순단 시에도 앱 기동 가능 */
    @Volatile
    private var pkTypesLoaded = false

    @PostConstruct
    fun init() {
        logRetentionPolicy()
    }

    private fun logRetentionPolicy() {
        val hours = syncConfig.changeTrackingRetentionHours
        val alertThresholdHours = hours / 2
        log.info {
            "CT Retention 정책: ${hours}h (${hours / 24}일) / " +
                    "leading-alert 임계값: ${alertThresholdHours}h (${alertThresholdHours / 24}일) — " +
                    "MSSQL CHANGE_TRACKING_RETENTION_PERIOD와 일치 확인 필수"
        }
    }

    /**
     * INFORMATION_SCHEMA.COLUMNS에서 각 테이블의 PK 컬럼 타입을 조회하여 캐싱.
     * Stage 2 VALUES JOIN에서 CAST(? AS TYPE)으로 암묵적 NVARCHAR 변환(→ 테이블 스캔) 방지.
     */
    private fun loadPkColumnTypes() {
        mssqlJdbc.dataSource!!.connection.use { conn ->
            for ((tableName, handlers) in registry.registry) {
                val pkCols = handlers.first().mssqlPkColumns
                val placeholders = pkCols.joinToString(",") { "?" }
                val sql = """
                    SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH,
                           NUMERIC_PRECISION, NUMERIC_SCALE
                    FROM INFORMATION_SCHEMA.COLUMNS
                    WHERE TABLE_SCHEMA = 'dbo' AND TABLE_NAME = ?
                      AND COLUMN_NAME IN ($placeholders)
                """.trimIndent()

                conn.prepareStatement(sql).use { ps ->
                    ps.setString(1, tableName)
                    pkCols.forEachIndexed { i, col -> ps.setString(i + 2, col) }
                    ps.executeQuery().use { rs ->
                        val metaMap = mutableMapOf<String, PkColumnMeta>()
                        while (rs.next()) {
                            val colName = rs.getString("COLUMN_NAME")
                            metaMap[colName] = PkColumnMeta(
                                columnName = colName,
                                dataType = rs.getString("DATA_TYPE"),
                                charMaxLength = rs.getObject("CHARACTER_MAXIMUM_LENGTH")
                                    ?.let { (it as Number).toInt() },
                                numericPrecision = rs.getObject("NUMERIC_PRECISION")
                                    ?.let { (it as Number).toInt() },
                                numericScale = rs.getObject("NUMERIC_SCALE")
                                    ?.let { (it as Number).toInt() }
                            )
                        }
                        pkTypeCache[tableName] = pkCols.map { col ->
                            metaMap[col] ?: throw IllegalStateException(
                                "PK 컬럼 타입 미발견: $tableName.$col — INFORMATION_SCHEMA 확인 필요"
                            )
                        }
                    }
                }
            }
        }
        log.info {
            "PK 컬럼 타입 캐시 로드 완료: " +
                    pkTypeCache.entries.joinToString { (t, metas) ->
                        "$t(${metas.joinToString { "${it.columnName}:${it.dataType}" }})"
                    }
        }
    }

    /**
     * PK 타입 캐시 lazy 로딩.
     * 기동 시점에 MSSQL 순단이면 앱이 crashloop 되는 것을 방지 —
     * 첫 폴링 시 로드 시도, 실패하면 다음 사이클 재시도.
     */
    private fun ensurePkTypesLoaded() {
        if (pkTypesLoaded) return
        synchronized(this) {
            if (pkTypesLoaded) return
            loadPkColumnTypes()
            pkTypesLoaded = true
        }
    }

    // ─────────────── Polling Entry Point ───────────────

    @Scheduled(fixedDelayString = "\${sync.polling-interval-ms:30000}")
    fun poll() = runBlocking {
        try {
            withTimeout(POLL_TIMEOUT_MS) { doPoll() }
        } catch (e: TimeoutCancellationException) {
            log.error { "폴 사이클 타임아웃 (${POLL_TIMEOUT_MS / 1000}초 초과) — 다음 사이클 재시도" }
        } catch (e: Exception) {
            log.error(e) { "폴 사이클 최상위 예외 — 다음 사이클 재시도" }
        }
    }

    private suspend fun doPoll() {
        withContext(Dispatchers.IO) { ensurePkTypesLoaded() }

        val currentVersion = withContext(Dispatchers.IO) {
            runCatching {
                mssqlJdbc.queryForObject("SELECT CHANGE_TRACKING_CURRENT_VERSION()", Long::class.java)
            }.getOrNull()
        }
        if (currentVersion == null) {
            log.warn { "CHANGE_TRACKING_CURRENT_VERSION() returned null — MSSQL CT 비활성화 상태?" }
            return
        }

        val enabledTables = controlRepo.findAllEnabled()
        if (enabledTables.isEmpty()) return

        // ★ 테이블명으로 그룹핑 → 테이블당 CHANGETABLE 1회 (dedup)
        val grouped = enabledTables.groupBy { it.tableName }
        for ((tableName, groups) in grouped) {
            try {
                pollTableGrouped(tableName, groups, currentVersion)
            } catch (e: Exception) {
                log.error(e) { "[$tableName] 폴 사이클 예외 — 다음 사이클 재시도" }
                for (g in groups) {
                    runCatching { controlRepo.markError(tableName, g.syncGroup, e.message?.take(500)) }
                }
            }
        }
    }

    // ─────────────── Table Polling (grouped) ───────────────

    private suspend fun pollTableGrouped(
        tableName: String,
        groups: List<CtSyncControl>,
        currentVersion: Long
    ) {
        groups.minByOrNull { it.lastSyncAt ?: OffsetDateTime.MIN }
            ?.let { checkRetentionLeadingAlert(it) }

        val handlers = registry.find(tableName)
        if (handlers.isNullOrEmpty()) {
            log.warn { "[$tableName] 등록된 핸들러 없음 — 스킵" }
            return
        }
        val pkCols = handlers.first().mssqlPkColumns
        val pkTypes = pkTypeCache[tableName]
            ?: throw IllegalStateException("[$tableName] PK 타입 캐시 없음")

        val versions = groups.mapNotNull { it.lastSyncVersion }
        if (versions.isEmpty()) {
            for (g in groups) {
                controlRepo.markError(tableName, g.syncGroup, "lastSyncVersion null — 베이스라인 필요")
            }
            return
        }
        val minLastVersion = versions.min()
        if (minLastVersion >= currentVersion) return

        // minValid 체크
        val minValid = withContext(Dispatchers.IO) {
            mssqlJdbc.dataSource!!.connection.use { conn ->
                fetchMinValidVersion(conn, tableName)
            }
        }
        if (minValid == null) {
            log.error { "[$tableName] CHANGE_TRACKING_MIN_VALID_VERSION null — CT 비활성화" }
            for (g in groups) {
                controlRepo.disable(tableName, g.syncGroup)
                controlRepo.markError(tableName, g.syncGroup, "CT disabled: MIN_VALID_VERSION null")
            }
            return
        }
        if (minLastVersion < minValid) {
            log.error { "[$tableName] Re-baseline 필요: minLastSync=$minLastVersion < minValid=$minValid" }
            for (g in groups) {
                if ((g.lastSyncVersion ?: 0) < minValid) {
                    controlRepo.disable(tableName, g.syncGroup)
                    controlRepo.markError(tableName, g.syncGroup,
                        "Re-baseline required: lastSync=${g.lastSyncVersion} < minValid=$minValid")
                }
            }
            return
        }

        val isMultiGroup = groups.size > 1
                && groups.any { it.syncGroup in OrderCategoryResolver.ORDER_CATEGORIES }
        val groupVersions = groups.associate { it.syncGroup to (it.lastSyncVersion ?: 0L) }
            .toMutableMap()
        val step = syncConfig.chunkVersionStep
        var fromVersion = minLastVersion
        var totalApplied = 0

        // ─── 버전 윈도우 청크 루프 ───
        while (fromVersion < currentVersion) {
            val toVersion = minOf(fromVersion + step, currentVersion)

            // ★ Stage 1: CT 내부 테이블만 조회 — 원본 JOIN 없으므로 SNAPSHOT 불필요, READ COMMITTED로 충분
            val stage1Start = System.currentTimeMillis()
            val ctKeys = withContext(Dispatchers.IO) {
                mssqlJdbc.dataSource!!.connection.use { conn ->
                    fetchCtKeys(conn, tableName, pkCols, fromVersion, toVersion)
                }
            }
            val stage1Elapsed = System.currentTimeMillis() - stage1Start
            log.info { "[$tableName] Stage1(CT keys): ${ctKeys.size}건, ${stage1Elapsed}ms (ver $fromVersion→$toVersion)" }

            // Fast path: 빈 청크 → watermark만 전진
            if (ctKeys.isEmpty()) {
                for ((sg, ver) in groupVersions) {
                    if (ver < toVersion) {
                        controlRepo.updateLastSync(tableName, sg, toVersion)
                        groupVersions[sg] = toVersion
                    }
                }
                fromVersion = toVersion
                continue
            }

            // ★ Stage 2: I/U의 PK seek 배치 조회 (DELETE는 PK만으로 충분)
            val iuKeys = ctKeys.filter { it.op != "D" }
            val stage2Start = System.currentTimeMillis()
            val fullRowMap: Map<String, Map<String, Any?>> = if (iuKeys.isNotEmpty()) {
                val batchSize = MSSQL_MAX_PARAMS / pkCols.size
                withContext(Dispatchers.IO) {
                    mssqlJdbc.dataSource!!.connection.use { conn ->
                        conn.transactionIsolation = ISQLServerConnection.TRANSACTION_SNAPSHOT
                        fetchRowsByPkBatch(conn, tableName, pkCols, pkTypes, iuKeys.map { it.pks }, batchSize)
                    }
                }
            } else emptyMap()
            val stage2Elapsed = System.currentTimeMillis() - stage2Start
            if (iuKeys.isNotEmpty()) {
                log.info { "[$tableName] Stage2(PK seek): ${iuKeys.size}건 요청→${fullRowMap.size}건 조회, ${stage2Elapsed}ms" }
            }

            // Merge: CT keys + full rows
            val changes = mutableListOf<Map<String, Any?>>()
            var skippedByRace = 0
            for (key in ctKeys) {
                if (key.op == "D") {
                    changes.add(key.pks.toMutableMap().apply { put("SYS_CHANGE_OPERATION", "D") })
                } else {
                    val pkKey = toPkKey(pkCols, key.pks)
                    val fullRow = fullRowMap[pkKey]
                    if (fullRow == null) {
                        skippedByRace++
                        continue  // Stage1↔2 레이스: 행 삭제됨 → 스킵, 다음 DELETE로 수렴
                    }
                    changes.add(fullRow.toMutableMap().apply { put("SYS_CHANGE_OPERATION", key.op) })
                }
            }
            if (skippedByRace > 0) {
                log.warn { "[$tableName] Stage1↔2 레이스: ${skippedByRace}건 스킵 (원본 삭제됨, 다음 DELETE로 수렴)" }
            }
            // Guard: 50% 이상 미매칭이면 진짜 레이스가 아니라 PK 타입 불일치 의심 → 청크 실패
            if (iuKeys.isNotEmpty() && skippedByRace > iuKeys.size / 2) {
                throw IllegalStateException(
                    "[$tableName] Stage1↔2 PK 키 불일치 의심: ${skippedByRace}/${iuKeys.size}건 미매칭 — " +
                            "PK 타입(toRow 변환) 확인 필요"
                )
            }

            // Apply: 그룹별 분배 또는 단일 그룹
            val activeGroups = groupVersions.filter { it.value < toVersion }.keys

            if (isMultiGroup) {
                val distStart = System.currentTimeMillis()
                val distributed = withContext(Dispatchers.IO) {
                    distributeByCategory(changes, tableName, activeGroups)
                }
                val distElapsed = System.currentTimeMillis() - distStart
                log.info { "[$tableName] Category분배: ${distElapsed}ms, 그룹별=${distributed.mapValues { it.value.size }}" }

                if (distributed.values.any { it.isNotEmpty() }) {
                    val applyStart = System.currentTimeMillis()
                    applyService.applyGroupedInTransaction(handlers, distributed, tableName, toVersion)
                    val applyElapsed = System.currentTimeMillis() - applyStart
                    totalApplied += distributed.values.sumOf { it.size }
                    log.info { "[$tableName] PG적용(grouped): ${distributed.values.sumOf { it.size }}건, ${applyElapsed}ms" }
                } else {
                    for (sg in activeGroups) {
                        controlRepo.updateLastSync(tableName, sg, toVersion)
                    }
                }
            } else {
                if (changes.isNotEmpty()) {
                    val applyStart = System.currentTimeMillis()
                    for (sg in activeGroups) {
                        applyService.applyInTransaction(handlers, changes, tableName, sg, toVersion)
                    }
                    val applyElapsed = System.currentTimeMillis() - applyStart
                    totalApplied += changes.size
                    log.info { "[$tableName] PG적용(single): ${changes.size}건, ${applyElapsed}ms" }
                } else {
                    for (sg in activeGroups) {
                        controlRepo.updateLastSync(tableName, sg, toVersion)
                    }
                }
            }

            for (sg in activeGroups) {
                groupVersions[sg] = toVersion
            }

            log.info {
                "[$tableName] 청크 완료: $fromVersion→$toVersion " +
                        "(CT:${ctKeys.size}, 적용:${changes.size}, 레이스스킵:$skippedByRace)"
            }
            fromVersion = toVersion
        }

        for (g in groups) {
            controlRepo.clearError(tableName, g.syncGroup)
        }
        if (totalApplied > 0) {
            log.info { "[$tableName] 동기화 완료: ${totalApplied}건 적용, version $minLastVersion→$currentVersion" }
        }
    }

    // ─────────────── MSSQL Queries ───────────────

    private fun fetchMinValidVersion(conn: Connection, tableName: String): Long? {
        conn.prepareStatement("SELECT CHANGE_TRACKING_MIN_VALID_VERSION(OBJECT_ID(?))").use { ps ->
            ps.setString(1, tableName)
            ps.executeQuery().use { rs ->
                if (!rs.next()) return null
                val v = rs.getLong(1)
                return if (rs.wasNull()) null else v
            }
        }
    }

    /**
     * Stage 1: CT 내부 테이블만 조회 — LEFT JOIN 없음, 가볍고 예측 가능.
     * DELETE는 여기서 확정 (PK만으로 충분).
     */
    private fun fetchCtKeys(
        conn: Connection,
        tableName: String,
        pkCols: List<String>,
        fromVersion: Long,
        toVersion: Long
    ): List<CtChangeKey> {
        val pkSelectSql = pkCols.joinToString(", ") { "ct.[$it]" }
        val sql = """
            SELECT ct.SYS_CHANGE_OPERATION, $pkSelectSql
            FROM CHANGETABLE(CHANGES dbo.[$tableName], ?) ct
            WHERE ct.SYS_CHANGE_VERSION <= ?
        """.trimIndent()

        val results = mutableListOf<CtChangeKey>()
        conn.prepareStatement(sql).use { ps ->
            ps.queryTimeout = MSSQL_QUERY_TIMEOUT_SEC
            ps.setLong(1, fromVersion)
            ps.setLong(2, toVersion)
            ps.executeQuery().use { rs ->
                while (rs.next()) {
                    val row = rs.toRow()
                    val op = row["SYS_CHANGE_OPERATION"] as? String ?: continue
                    results.add(CtChangeKey(op, pkCols.associateWith { row[it] }))
                }
            }
        }
        return results
    }

    /**
     * Stage 2: I/U 행의 PK seek 배치 조회.
     * VALUES JOIN + CAST로 PK index seek 보장.
     * 배치 크기 = MSSQL_MAX_PARAMS / pkColumnCount (동적, 파라미터 2100 상한 방어).
     */
    private fun fetchRowsByPkBatch(
        conn: Connection,
        tableName: String,
        pkCols: List<String>,
        pkTypes: List<PkColumnMeta>,
        pkValuesList: List<Map<String, Any?>>,
        batchSize: Int
    ): Map<String, Map<String, Any?>> {
        val result = mutableMapOf<String, Map<String, Any?>>()

        for (batch in pkValuesList.chunked(batchSize)) {
            val valuesRow = pkTypes.joinToString(", ") { it.castExpression }
            val valuesClause = batch.joinToString(", ") { "($valuesRow)" }
            val pkColList = pkCols.joinToString(", ") { "[$it]" }
            val joinCond = pkCols.joinToString(" AND ") { "t.[$it] = pk.[$it]" }

            val sql = """
                SELECT t.*
                FROM dbo.[$tableName] t
                INNER JOIN (VALUES $valuesClause) AS pk($pkColList)
                ON $joinCond
            """.trimIndent()

            conn.prepareStatement(sql).use { ps ->
                ps.queryTimeout = MSSQL_QUERY_TIMEOUT_SEC
                var paramIdx = 1
                for (pkValues in batch) {
                    for (col in pkCols) {
                        ps.setObject(paramIdx++, pkValues[col])
                    }
                }
                ps.executeQuery().use { rs ->
                    while (rs.next()) {
                        val row = rs.toRow()
                        result[toPkKey(pkCols, row)] = row
                    }
                }
            }
        }
        return result
    }

    // ─────────────── Category Distribution ───────────────

    /**
     * 변경분을 의뢰 카테고리별로 분배.
     * - DELETE → 모든 활성 그룹 (카테고리 판별 불가, idempotent delete)
     * - I/U → 배치 카테고리 조회 후 해당 그룹에 분배
     * - 카테고리 불명 → 스킵 + WARN (원본 주문 삭제 추정, 다음 DELETE로 수렴)
     */
    private fun distributeByCategory(
        changes: List<Map<String, Any?>>,
        tableName: String,
        activeGroups: Set<String>
    ): Map<String, List<Map<String, Any?>>> {
        // 비카테고리 그룹이 섞여 들어오면 설정 오류 — 조기 발견
        val nonCategoryGroups = activeGroups.filter { it !in OrderCategoryResolver.ORDER_CATEGORIES }
        require(nonCategoryGroups.isEmpty()) {
            "[$tableName] distributeByCategory에 비카테고리 그룹 진입: $nonCategoryGroups — ct_sync_control 설정 확인 필요"
        }

        val result = activeGroups.associateWith { mutableListOf<Map<String, Any?>>() }

        val deletes = mutableListOf<Map<String, Any?>>()
        val nonDeletes = mutableListOf<Map<String, Any?>>()
        for (row in changes) {
            if ((row["SYS_CHANGE_OPERATION"] as? String) == "D") deletes.add(row)
            else nonDeletes.add(row)
        }

        // DELETE → 모든 활성 그룹 (idempotent)
        for (row in deletes) {
            for (sg in activeGroups) {
                result[sg]!!.add(row)
            }
        }

        if (nonDeletes.isEmpty()) return result

        // 카테고리 판별: LabRegInfo는 인라인, 나머지는 배치 조회
        val dateCol: String?
        val noCol: String?
        when (tableName) {
            "LabRegInfo" -> { dateCol = null; noCol = null }
            "LabRegOrder", "LabRegTest", "LabRegSample" -> { dateCol = "LabRegDate"; noCol = "LabRegNo" }
            "LabTransTotalCustomData" -> { dateCol = "CLabRegDate"; noCol = "CLabRegNo" }
            else -> { dateCol = null; noCol = null }
        }

        val categoryMap: Map<String, String> = if (dateCol != null && noCol != null) {
            val pairs = nonDeletes.mapNotNull { row ->
                val d = row[dateCol] ?: return@mapNotNull null
                val n = row[noCol] ?: return@mapNotNull null
                d to n
            }.toSet()
            categoryResolver.lookupCategories(pairs)
        } else emptyMap()

        var skippedCount = 0
        for (row in nonDeletes) {
            val category: String? = when (tableName) {
                "LabRegInfo" -> categoryResolver.resolveFromRow(row)
                "LabRegOrder", "LabRegTest", "LabRegSample" -> {
                    categoryMap[OrderCategoryResolver.categoryKey(row["LabRegDate"], row["LabRegNo"])]
                }
                "LabTransTotalCustomData" -> {
                    categoryMap[OrderCategoryResolver.categoryKey(row["CLabRegDate"], row["CLabRegNo"])]
                }
                else -> null
            }

            if (category == null) {
                skippedCount++
                continue
            }
            result[category]?.add(row)
        }

        if (skippedCount > 0) {
            log.warn {
                "[$tableName] 카테고리 판별 불가 ${skippedCount}건 스킵 " +
                        "(원본 주문 삭제 추정, 다음 DELETE로 수렴)"
            }
        }

        return result
    }

    // ─────────────── Utility ───────────────

    private fun checkRetentionLeadingAlert(ctrl: CtSyncControl) {
        val lastSyncAt = ctrl.lastSyncAt ?: return
        val alertThresholdHours = syncConfig.changeTrackingRetentionHours / 2
        val alertBoundary = OffsetDateTime.now().minusHours(alertThresholdHours)
        if (lastSyncAt.isBefore(alertBoundary)) {
            val elapsedHours = java.time.Duration.between(lastSyncAt, OffsetDateTime.now()).toHours()
            log.warn {
                "[${ctrl.tableName}] CT Retention 경고: 마지막 동기화 ${elapsedHours}h 전 " +
                        "(임계값 ${alertThresholdHours}h / retention ${syncConfig.changeTrackingRetentionHours}h). " +
                        "CT 만료 전 조치 필요."
            }
        }
    }

    /** PK 값으로 문자열 키 생성 — Stage 1↔2 매칭 및 dedup용 */
    private fun toPkKey(pkCols: List<String>, row: Map<String, Any?>): String =
        pkCols.joinToString("|") { row[it]?.toString() ?: "" }
}
