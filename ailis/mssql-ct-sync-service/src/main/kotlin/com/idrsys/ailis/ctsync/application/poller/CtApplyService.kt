package com.idrsys.ailis.ctsync.application.poller

import com.idrsys.ailis.ctsync.adapter.persistence.CtSyncControlRepository
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * CT 변경분을 PG 트랜잭션 안에서 적용 + watermark 갱신.
 *
 * @Transactional("pgTransactionManager") — suspend 함수에 적용되어 R2DBC 트랜잭션으로 동작.
 * 핸들러 팬아웃(LabTestCode 4개 등)과 watermark 갱신이 하나의 트랜잭션으로 묶임.
 * 실패 시 롤백 → 다음 폴 사이클에 멱등 재시도.
 */
@Service
class CtApplyService(
    private val controlRepo: CtSyncControlRepository
) {

    @Transactional("pgTransactionManager")
    suspend fun applyInTransaction(
        handlers: List<TableSyncHandler>,
        changes: List<Map<String, Any?>>,
        tableName: String,
        syncGroup: String,
        syncVersion: Long
    ) {
        changes.forEach { row ->
            val op = row["SYS_CHANGE_OPERATION"] as? String ?: return@forEach
            handlers.forEach { handler ->
                when (op) {
                    "I", "U" -> handler.upsert(row)
                    "D"      -> handler.delete(row)
                }
            }
        }
        controlRepo.updateLastSync(tableName, syncGroup, syncVersion)
    }

    /**
     * 그룹 dedup용: 전 그룹의 changes 적용 + 전 그룹 watermark 갱신을 단일 PG 트랜잭션으로.
     * 실패 시 전체 롤백 → 다음 사이클에서 min watermark부터 재시도.
     */
    @Transactional("pgTransactionManager")
    suspend fun applyGroupedInTransaction(
        handlers: List<TableSyncHandler>,
        groupedChanges: Map<String, List<Map<String, Any?>>>,
        tableName: String,
        syncVersion: Long
    ) {
        for ((syncGroup, changes) in groupedChanges) {
            changes.forEach { row ->
                val op = row["SYS_CHANGE_OPERATION"] as? String ?: return@forEach
                handlers.forEach { handler ->
                    when (op) {
                        "I", "U" -> handler.upsert(row)
                        "D"      -> handler.delete(row)
                    }
                }
            }
            controlRepo.updateLastSync(tableName, syncGroup, syncVersion)
        }
    }
}
