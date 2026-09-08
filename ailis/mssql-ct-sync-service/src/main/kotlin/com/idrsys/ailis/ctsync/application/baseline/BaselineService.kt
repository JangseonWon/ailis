package com.idrsys.ailis.ctsync.application.baseline

import com.idrsys.ailis.ctsync.adapter.persistence.CtSyncControlRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.application.sync.TableSyncRegistry
import com.idrsys.ailis.ctsync.infrastructure.transform.toRow
import com.microsoft.sqlserver.jdbc.ISQLServerConnection
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.postgresql.copy.CopyManager
import org.postgresql.core.BaseConnection
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Service
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import java.io.PipedInputStream
import java.io.PipedOutputStream
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import javax.sql.DataSource

/**
 * 테이블별 베이스라인 (풀카피) 서비스.
 *
 * [일반 테이블 (15개)]
 *   MSSQL SNAPSHOT 격리 SELECT → 메모리 수집 → 단일 PG 트랜잭션: TRUNCATE + 전체 upsert + control 갱신
 *   원자성 보장: TransactionalOperator로 TRUNCATE와 upsert를 같은 트랜잭션으로 묶음
 *
 * [대형 테이블: LabRegResult, LabTransTotalCustomData]
 *   MSSQL SNAPSHOT → CopyManager로 staging 테이블에 선적재 (트랜잭션 밖, 인덱스 포함 생성)
 *   → rename swap (단일 tx via TransactionalOperator): real → old_tmp, staging → real, DROP old_tmp
 *
 * [LabRegFile - 멀티타겟 대형]
 *   청크 단위 처리 유지 (두 테이블 복잡 라우팅으로 staging 미적용)
 *   Known limitation: TRUNCATE 후 청크 실패 시 부분 적재 가능.
 *   실질적 위험: 초기 배포 1회 + re-baseline은 32일 다운타임 이후에만 발생
 *
 * 중복 실행 방지: 인메모리 락 (파드 재시작 시 자동 해제)
 *
 * 트랜잭션 방식: TransactionalOperator (프로그래밍 방식) — self-invocation 프록시 우회 문제 방지
 */
@Service
class BaselineService(
    private val registry: TableSyncRegistry,
    private val controlRepo: CtSyncControlRepository,
    private val executor: PgUpsertExecutor,
    @Qualifier("MSSQL_JDBC") private val mssqlJdbc: JdbcTemplate,
    @Qualifier("PG_DB_CLIENT") private val pgClient: DatabaseClient,
    @Qualifier("PG_JDBC_DATASOURCE") private val pgJdbcDs: DataSource,
    @Qualifier("pgTxOperator") private val txOperator: TransactionalOperator,
) {
    private val log = KotlinLogging.logger {}

    // tableName → running 여부 (in-memory 락)
    private val runningTables = ConcurrentHashMap<String, Boolean>()

    // CopyManager 방식: mapForCopy() 컬럼 매핑을 통해 MSSQL→PG 변환 후 COPY
    private val copyManagerTables = setOf(
        "LabRegResult",             // 20.5M
        "LabTransTotalCustomData",  //  5.7M
        "LabRegInfo",               //  1.34M — side-effect는 CT 폴링에서 처리
    )

    // 청크 스트리밍 방식: PG lookup 필요 또는 CopyManager 비호환 테이블
    private val streamingLargeTables = setOf(
        "LabRegFile",               // 멀티타겟 라우팅
        "LabRegOrder",              //  1.4M — PG lookup (findPatientCodes)
        "LabRegTest",               //  1.4M — UPDATE only
        "LabRegSample",             //  1.36M — PG lookup (findNextSpcmNo)
        "GeneDataResult",           //  869K — JSONB merge
        "LabRegInfoFile",           //  2.5M — PG lookup (findPatientAtchGrupId), 공유 테이블 조건부 DELETE
    )

    fun isRunning(tableName: String): Boolean = runningTables.containsKey(tableName)
    fun runningTableNames(): List<String> = runningTables.keys().toList()

    /**
     * 베이스라인 실행 진입점.
     * @return 적재 행수
     */
    suspend fun run(tableName: String): Long {
        if (runningTables.putIfAbsent(tableName, true) != null) {
            throw IllegalStateException("[$tableName] 베이스라인 이미 진행 중")
        }
        return try {
            withContext(NonCancellable) { execute(tableName) }
        } finally {
            runningTables.remove(tableName)
        }
    }

    private suspend fun execute(tableName: String): Long {
        val handlers = registry.find(tableName)
            ?: throw IllegalArgumentException("[$tableName] 등록된 핸들러 없음")

        return when {
            tableName in copyManagerTables    -> runCopyManager(tableName, handlers)
            tableName in streamingLargeTables -> runStreamingLargeBaseline(tableName, handlers, chunkSize = 5_000)
            else                              -> runStreamingBaseline(tableName, handlers)
        }
    }

    // -------------------------------------------------------------------------
    // 일반 테이블 경로 (단일 PG 트랜잭션)
    // -------------------------------------------------------------------------

    private suspend fun runStreamingBaseline(
        tableName: String,
        handlers: List<TableSyncHandler>,
    ): Long {
        // MSSQL SNAPSHOT 격리: CT 버전 캡처 + 전체 행 읽기를 동일 스냅샷에서 수행
        val (ctVersion, allRows) = withContext(Dispatchers.IO) {
            mssqlJdbc.dataSource!!.connection.use { conn ->
                conn.transactionIsolation = ISQLServerConnection.TRANSACTION_SNAPSHOT
                conn.autoCommit = false
                try {
                    val version = captureVersionOnConn(conn)
                    val rows = mutableListOf<Map<String, Any?>>()
                    conn.prepareStatement("SELECT * FROM dbo.[$tableName]").use { ps ->
                        ps.executeQuery().use { rs ->
                            while (rs.next()) rows.add(rs.toRow())
                        }
                    }
                    conn.commit()
                    version to rows
                } catch (e: Exception) {
                    conn.rollback()
                    throw e
                }
            }
        }

        log.info { "[$tableName] MSSQL SNAPSHOT 전체 조회 완료: ${allRows.size}행, PG 단일 트랜잭션 적재 시작" }

        // TransactionalOperator: TRUNCATE + 전체 upsert를 단일 PG 트랜잭션으로 묶음
        txOperator.executeAndAwait {
            handlers.flatMap { it.baselineTruncateTables }.distinct().forEach { (schema, table) ->
                pgClient.sql("TRUNCATE $schema.$table").fetch().rowsUpdated().awaitSingleOrNullKt()
                log.info { "TRUNCATE $schema.$table 완료" }
            }
            rows@ for (row in allRows) {
                handlers.forEach { it.upsert(row) }
            }
        }

        controlRepo.setBaseline(tableName, ctVersion, allRows.size.toLong())
        log.info { "[$tableName] 베이스라인 완료: ${allRows.size}행, ctVersion=$ctVersion" }
        return allRows.size.toLong()
    }

    // -------------------------------------------------------------------------
    // LabRegFile 청크 스트리밍 경로 (멀티타겟 known limitation)
    // -------------------------------------------------------------------------

    private suspend fun runStreamingLargeBaseline(
        tableName: String,
        handlers: List<TableSyncHandler>,
        chunkSize: Int
    ): Long {
        // Known limitation: TRUNCATE 후 청크 실패 시 부분 적재 상태가 됨.
        // LabRegFile은 두 테이블(tbs_tst_report, csy_atch_file) 복잡 라우팅으로 staging 미적용.
        // 실질적 위험도: 초기 배포 1회 + re-baseline은 32일 다운타임 이후에만 발생.
        val targets = handlers.flatMap { it.baselineTruncateTables }.distinct()
        targets.forEach { (schema, table) ->
            pgClient.sql("TRUNCATE $schema.$table")
                .fetch().rowsUpdated()
                .awaitSingleOrNullKt()
            log.info { "TRUNCATE $schema.$table 완료" }
        }

        // 공유 테이블용 조건부 DELETE (TRUNCATE 대신 자기 레코드만 정리)
        handlers.flatMap { it.baselinePreCleanupSql }.distinct().forEach { sql ->
            pgClient.sql(sql).fetch().rowsUpdated().awaitSingleOrNullKt()
            log.info { "Pre-cleanup 실행: $sql" }
        }

        var rowCnt = 0L
        val rows = mutableListOf<Map<String, Any?>>()

        // MSSQL SNAPSHOT 격리로 일관성 있는 전체 스캔
        val ctVersion = withContext(Dispatchers.IO) {
            mssqlJdbc.dataSource!!.connection.use { conn ->
                conn.transactionIsolation = ISQLServerConnection.TRANSACTION_SNAPSHOT
                conn.autoCommit = false
                try {
                    val version = captureVersionOnConn(conn)
                    conn.prepareStatement("SELECT * FROM dbo.[$tableName]").use { ps ->
                        ps.executeQuery().use { rs ->
                            while (rs.next()) {
                                rows.add(rs.toRow())
                                if (rows.size >= chunkSize) {
                                    val chunk = rows.toList()
                                    rows.clear()
                                    kotlinx.coroutines.runBlocking {
                                        txOperator.executeAndAwait {
                                            chunk.forEach { row -> handlers.forEach { it.upsert(row) } }
                                        }
                                    }
                                    rowCnt += chunk.size
                                    log.debug { "[$tableName] 스트리밍 진행: $rowCnt 행" }
                                }
                            }
                        }
                    }
                    conn.commit()
                    version
                } catch (e: Exception) {
                    conn.rollback()
                    throw e
                }
            }
        }

        if (rows.isNotEmpty()) {
            txOperator.executeAndAwait {
                rows.forEach { row -> handlers.forEach { it.upsert(row) } }
            }
            rowCnt += rows.size
        }

        controlRepo.setBaseline(tableName, ctVersion, rowCnt)
        log.info { "[$tableName] 베이스라인 완료: $rowCnt 행, ctVersion=$ctVersion" }
        return rowCnt
    }

    // -------------------------------------------------------------------------
    // CopyManager 경로 (LabRegResult, LabTransTotalCustomData)
    // -------------------------------------------------------------------------

    private suspend fun runCopyManager(
        tableName: String,
        handlers: List<TableSyncHandler>,
    ): Long {
        val handler = handlers.first { it.baselineTruncateTables.isNotEmpty() }
        val schema  = handler.targetSchema
        val table   = handler.targetTable
        val staging = "${table}_baseline_stg"

        log.info { "[$tableName] CopyManager 경로: staging=$staging" }

        // staging 테이블 생성 (INCLUDING ALL: 인덱스·제약 포함 → rename swap 후 즉시 운영 가능)
        withContext(Dispatchers.IO) {
            pgJdbcDs.connection.use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.execute("DROP TABLE IF EXISTS $schema.$staging")
                    stmt.execute("CREATE TABLE $schema.$staging (LIKE $schema.$table INCLUDING ALL)")
                }
            }
        }

        // MSSQL SNAPSHOT → staging CopyManager 적재
        // ctVersion 캡처와 데이터 SELECT를 동일 커넥션·동일 스냅샷에서 수행하여 일관성 보장
        var rowCnt: Long
        var ctVersion: Long
        val executor = Executors.newSingleThreadExecutor()
        try {
            val (version, written) = withContext(Dispatchers.IO) {
                pgJdbcDs.connection.use { pgConn ->
                    val copyManager = CopyManager(pgConn.unwrap(BaseConnection::class.java))
                    val colNames = getColumnNames(schema, table)
                    val copyInSql = "COPY $schema.$staging (${colNames.joinToString(", ") { "\"$it\"" }}) FROM STDIN WITH (FORMAT text, DELIMITER E'\\t', NULL '\\N')"

                    val pipe = PipedOutputStream()
                    val input = PipedInputStream(pipe, 1 shl 20)

                    val writerFuture = executor.submit<Pair<Long, Long>> {
                        var cnt = 0L
                        // 단일 MSSQL 커넥션 + SNAPSHOT 격리: CT 버전 캡처 + 전체 스캔을 동일 스냅샷에서 수행
                        mssqlJdbc.dataSource!!.connection.use { mssqlConn ->
                            mssqlConn.transactionIsolation = ISQLServerConnection.TRANSACTION_SNAPSHOT
                            mssqlConn.autoCommit = false
                            try {
                                val ver = captureVersionOnConn(mssqlConn)
                                pipe.bufferedWriter(Charsets.UTF_8).use { writer ->
                                    mssqlConn.prepareStatement("SELECT * FROM dbo.[$tableName]").use { ps ->
                                        ps.executeQuery().use { rs ->
                                            while (rs.next()) {
                                                val row = rs.toRow()
                                                val mapped = handler.mapForCopy(row) ?: continue
                                                val line = colNames.joinToString("\t") { col ->
                                                    formatTsv(mapped[col])
                                                }
                                                writer.write(line)
                                                writer.write("\n")
                                                cnt++
                                            }
                                        }
                                    }
                                }
                                mssqlConn.commit()
                                ver to cnt
                            } catch (e: Exception) {
                                mssqlConn.rollback()
                                throw e
                            }
                        }
                    }

                    copyManager.copyIn(copyInSql, input)
                    writerFuture.get()
                }
            }
            ctVersion = version
            rowCnt = written

            log.info { "[$tableName] CopyManager staging 완료: $rowCnt 행, ctVersion=$ctVersion" }

            // TransactionalOperator: rename swap를 단일 PG 트랜잭션으로 묶음
            val tmpOld = "${table}_old_tmp"
            txOperator.executeAndAwait {
                pgClient.sql("ALTER TABLE $schema.$table RENAME TO $tmpOld").fetch().rowsUpdated().awaitSingleOrNullKt()
                pgClient.sql("ALTER TABLE $schema.$staging RENAME TO $table").fetch().rowsUpdated().awaitSingleOrNullKt()
                pgClient.sql("DROP TABLE $schema.$tmpOld").fetch().rowsUpdated().awaitSingleOrNullKt()
                controlRepo.setBaseline(tableName, ctVersion, rowCnt)
                log.info { "[$tableName] CopyManager rename swap 완료: $rowCnt 행, ctVersion=$ctVersion" }
            }

        } finally {
            executor.shutdown()
            // staging 잔재 정리 (실패 케이스)
            withContext(Dispatchers.IO) {
                runCatching {
                    pgJdbcDs.connection.use { conn ->
                        conn.createStatement().use { it.execute("DROP TABLE IF EXISTS $schema.$staging") }
                    }
                }
            }
        }

        return rowCnt
    }

    // -------------------------------------------------------------------------
    // CustContact 독립 베이스라인 (CT 폴링 미연동, 수동 실행)
    // -------------------------------------------------------------------------

    suspend fun runCustContactBaseline(): Long {
        if (runningTables.putIfAbsent("CustContact", true) != null) {
            throw IllegalStateException("[CustContact] 베이스라인 이미 진행 중")
        }
        return try {
            withContext(NonCancellable) { executeCustContactBaseline() }
        } finally {
            runningTables.remove("CustContact")
        }
    }

    private suspend fun executeCustContactBaseline(): Long {
        val schema = "sales_scm"
        val table = "scs_cust_contact"

        // 1. MSSQL에서 담당자 정보 수집
        val contacts = withContext(Dispatchers.IO) {
            val list = mutableListOf<Map<String, Any?>>()

            mssqlJdbc.dataSource!!.connection.use { conn ->
                // ProgCompCode (직거래처)
                conn.prepareStatement("""
                    SELECT CompCode, ManagerEmployeeName, CompPhoneNo, CompEmail
                    FROM dbo.ProgCompCode
                    WHERE ManagerEmployeeName IS NOT NULL AND ManagerEmployeeName <> ''
                """.trimIndent()).use { ps ->
                    ps.executeQuery().use { rs ->
                        while (rs.next()) {
                            list.add(mapOf(
                                "cust_cd"        to rs.getString("CompCode"),
                                "acct_charge_nm" to rs.getString("ManagerEmployeeName"),
                                "telno"          to rs.getString("CompPhoneNo"),
                                "phno"           to null,
                                "email"          to rs.getString("CompEmail"),
                            ))
                        }
                    }
                }

                // ProgCompSubCode (부속거래처)
                conn.prepareStatement("""
                    SELECT CompSubCode, CompSubManagerName, CompSubManagerPhoneNo
                    FROM dbo.ProgCompSubCode
                    WHERE CompSubManagerName IS NOT NULL AND CompSubManagerName <> ''
                      AND CompSubCode <> 'L0'
                """.trimIndent()).use { ps ->
                    ps.executeQuery().use { rs ->
                        while (rs.next()) {
                            list.add(mapOf(
                                "cust_cd"        to rs.getString("CompSubCode"),
                                "acct_charge_nm" to rs.getString("CompSubManagerName"),
                                "telno"          to null,
                                "phno"           to rs.getString("CompSubManagerPhoneNo"),
                                "email"          to null,
                            ))
                        }
                    }
                }
            }
            list
        }

        log.info { "[CustContact] MSSQL 수집 완료: ${contacts.size}건" }

        // 2. PG에서 cust_cd → cust_mst_id 매핑 조회
        val custMstIdMap = withContext(Dispatchers.IO) {
            pgJdbcDs.connection.use { conn ->
                val map = mutableMapOf<String, String>()
                conn.createStatement().use { stmt ->
                    stmt.executeQuery("SELECT cust_cd, cust_mst_id FROM $schema.scs_cust_mst").use { rs ->
                        while (rs.next()) {
                            map[rs.getString("cust_cd")] = rs.getString("cust_mst_id")
                        }
                    }
                }
                map
            }
        }

        // 3. TRUNCATE + INSERT (단일 트랜잭션)
        val now = LocalDateTime.now()
        var rowCnt = 0L

        txOperator.executeAndAwait {
            pgClient.sql("TRUNCATE $schema.$table").fetch().rowsUpdated().awaitSingleOrNullKt()
            log.info { "[CustContact] TRUNCATE 완료" }

            for (contact in contacts) {
                val custCd = contact["cust_cd"] as? String ?: continue
                val custMstId = custMstIdMap[custCd] ?: continue
                val acctChargeNm = contact["acct_charge_nm"] as? String ?: continue

                val row = mapOf(
                    "cust_mst_id"    to custMstId,
                    "cust_cd"        to custCd,
                    "acct_charge_nm" to acctChargeNm,
                    "telno"          to contact["telno"],
                    "phno"           to contact["phno"],
                    "email"          to contact["email"],
                    "use_yn"         to true,
                    "sms_recv_yn"    to false,
                    "creator"        to "CT_SYNC",
                    "create_dtime"   to now,
                    "updater"        to "CT_SYNC",
                    "update_dtime"   to now,
                )
                executor.insert(schema, table, row)
                rowCnt++
            }
        }

        log.info { "[CustContact] 베이스라인 완료: $rowCnt 행" }
        return rowCnt
    }

    // -------------------------------------------------------------------------
    // 유틸
    // -------------------------------------------------------------------------

    private fun captureVersionOnConn(conn: java.sql.Connection): Long {
        conn.createStatement().use { stmt ->
            stmt.executeQuery("SELECT CHANGE_TRACKING_CURRENT_VERSION()").use { rs ->
                if (rs.next()) return rs.getLong(1)
                throw IllegalStateException("CHANGE_TRACKING_CURRENT_VERSION() returned no rows")
            }
        }
    }

    private fun getColumnNames(schema: String, table: String): List<String> {
        return pgJdbcDs.connection.use { conn ->
            val rs = conn.metaData.getColumns(null, schema, table, null)
            val cols = mutableListOf<String>()
            while (rs.next()) cols.add(rs.getString("COLUMN_NAME"))
            cols
        }
    }

    private fun formatTsv(value: Any?): String = when (value) {
        null              -> "\\N"
        is String         -> value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r")
        is LocalDate      -> value.toString()
        is LocalDateTime  -> value.toString()
        is Boolean        -> if (value) "t" else "f"
        is BigDecimal     -> value.toPlainString()
        else              -> value.toString()
    }

    // R2DBC awaitSingleOrNull Kotlin 확장
    private suspend fun <T> reactor.core.publisher.Mono<T>.awaitSingleOrNullKt(): T? =
        this.awaitSingleOrNull()
}
