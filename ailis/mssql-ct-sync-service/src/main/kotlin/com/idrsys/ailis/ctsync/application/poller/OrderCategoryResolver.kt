package com.idrsys.ailis.ctsync.application.poller

import com.idrsys.ailis.ctsync.infrastructure.transform.toRow
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component

/**
 * 의뢰 카테고리 판별.
 *
 * MSSQL LabRegInfo의 IsTrustOrder + CenterCode 기준:
 *   - MED_FOUND : CenterCode = 'InterfaceGCLabs'  AND IsTrustOrder = 1  (의료재단)
 *   - OVERSEAS  : CenterCode = 'InterfaceRMSPlus'  AND IsTrustOrder = 1  (해외의뢰)
 *   - EXTERNAL  : 그 외 CenterCode               AND IsTrustOrder = 1  (외부의뢰)
 *   - MANUAL    : IsTrustOrder = 0                                       (수기의뢰)
 */
@Component
class OrderCategoryResolver(
    @Qualifier("MSSQL_JDBC") private val mssqlJdbc: JdbcTemplate
) {
    private val log = KotlinLogging.logger {}

    companion object {
        val ORDER_CATEGORIES = setOf("MED_FOUND", "OVERSEAS", "EXTERNAL", "MANUAL")

        /** 카테고리 조회/매칭용 키 — resolver와 poller가 동일 포맷 보장 */
        fun categoryKey(date: Any?, no: Any?): String = "$date|$no"
    }

    /** LabRegInfo 행에서 직접 판별 (CHANGETABLE 결과 row에 IsTrustOrder, CenterCode 포함) */
    fun resolveFromRow(row: Map<String, Any?>): String {
        val isTrustOrder = when (val v = row["IsTrustOrder"]) {
            is Boolean -> v
            is Number  -> v.toInt() == 1
            else       -> false
        }
        return categorize(isTrustOrder, row["CenterCode"] as? String)
    }

    /** LabRegDate + LabRegNo로 MSSQL LabRegInfo 조회 후 카테고리 판별 (단건) */
    fun lookupCategory(labRegDate: Any, labRegNo: Any): String? =
        try {
            val result = mssqlJdbc.queryForMap(
                "SELECT IsTrustOrder, CenterCode FROM dbo.LabRegInfo WHERE LabRegDate = ? AND LabRegNo = ?",
                labRegDate, labRegNo
            )
            val isTrustOrder = when (val v = result["IsTrustOrder"]) {
                is Boolean -> v
                is Number  -> v.toInt() == 1
                else       -> false
            }
            categorize(isTrustOrder, result["CenterCode"] as? String)
        } catch (e: Exception) {
            log.warn { "LabRegInfo 카테고리 조회 실패: date=$labRegDate, no=$labRegNo — ${e.message}" }
            null
        }

    /**
     * 배치 카테고리 조회 — N+1 제거용.
     * (LabRegDate, LabRegNo) 쌍을 500개씩 묶어 한 번에 조회.
     *
     * @param pairs (date, no) 쌍 컬렉션
     * @return "date|no" 문자열 키 → 카테고리 값 맵.
     *         조회 안 되는 쌍(원본 삭제됨)은 결과에 미포함 → 호출자에서 null 처리.
     */
    fun lookupCategories(pairs: Collection<Pair<Any, Any>>): Map<String, String> {
        if (pairs.isEmpty()) return emptyMap()

        val result = mutableMapOf<String, String>()
        val batchSize = 500  // 500쌍 × 2파라미터 = 1000, MSSQL 2100 상한 내 안전
        val totalStart = System.currentTimeMillis()

        for (batch in pairs.toSet().chunked(batchSize)) {
            val whereClauses = batch.joinToString(" OR ") { "(LabRegDate = ? AND LabRegNo = ?)" }
            val sql = "SELECT LabRegDate, LabRegNo, IsTrustOrder, CenterCode " +
                    "FROM dbo.LabRegInfo WHERE $whereClauses"

            try {
                val batchStart = System.currentTimeMillis()
                mssqlJdbc.dataSource!!.connection.use { conn ->
                    conn.prepareStatement(sql).use { ps ->
                        ps.queryTimeout = 60
                        var idx = 1
                        for ((date, no) in batch) {
                            ps.setObject(idx++, date)
                            ps.setObject(idx++, no)
                        }
                        ps.executeQuery().use { rs ->
                            while (rs.next()) {
                                val row = rs.toRow()
                                val key = categoryKey(row["LabRegDate"], row["LabRegNo"])
                                val isTrustOrder = when (val v = row["IsTrustOrder"]) {
                                    is Boolean -> v
                                    is Number  -> v.toInt() == 1
                                    else       -> false
                                }
                                result[key] = categorize(isTrustOrder, row["CenterCode"] as? String)
                            }
                        }
                    }
                }
                val batchElapsed = System.currentTimeMillis() - batchStart
                log.info { "LabRegInfo 카테고리 배치조회: ${batch.size}건, ${batchElapsed}ms" }
            } catch (e: Exception) {
                log.warn { "LabRegInfo 배치 카테고리 조회 실패 (${batch.size}건): ${e.message}" }
            }
        }

        val totalElapsed = System.currentTimeMillis() - totalStart
        log.info { "LabRegInfo 카테고리 전체조회 완료: ${pairs.size}건→${result.size}건 매칭, ${totalElapsed}ms" }
        return result
    }

    private fun categorize(isTrustOrder: Boolean, centerCode: String?) = when {
        !isTrustOrder                    -> "MANUAL"
        centerCode == "InterfaceGCLabs"  -> "MED_FOUND"
        centerCode == "InterfaceRMSPlus" -> "OVERSEAS"
        else                             -> "EXTERNAL"
    }
}
