package com.idrsys.ailis.cdcsync.application.sync

enum class SyncGroup {
    PARALLEL_PERIOD, // 병행기간 중에만 동기화 (오픈 후 비활성화)
    PRE_LAUNCH       // 오픈 전까지 유지 (코드성 데이터 등)
}

interface TableSyncHandler {
    val topic: String           // Debezium topic명 (mssql-gcgenome.LC32_GCGENOME.dbo.LabRegOrder)
    val targetSchema: String    // PG 스키마 (tst_scm)
    val targetTable: String     // PG 테이블명 (lab_reg_order)
    val pkColumns: List<String> // PG 기준 PK 컬럼명
    val group: SyncGroup        // 동기화 그룹

    // MSSQL 컬럼명 → PG 컬럼명 매핑 (key: MSSQL, value: PG)
    val columnMapping: Map<String, String>

    suspend fun upsert(row: Map<String, Any?>)
    suspend fun delete(row: Map<String, Any?>)
}
