package com.idrsys.ailis.fotst.adapter.repository.excelReqInfo

import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.fotst.domain.model.ExcelInfo
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface ExcelInfoDataRepository : CoroutineCrudRepository<ExcelInfo, String>

@Repository
class ExcelInfoRepositoryImpl(
    private val excelInfoDataRepository: ExcelInfoDataRepository,
    private val databaseClient: DatabaseClient
) : ExcelInfoRepository {

    override suspend fun save(excelInfo: ExcelInfo): ExcelInfo {
        return excelInfoDataRepository.save(excelInfo)
    }

    override suspend fun findById(id: String): ExcelInfo? {
        return excelInfoDataRepository.findById(id)
    }

    override suspend fun deleteById(id: String) {
        return excelInfoDataRepository.deleteById(id)
    }

    override suspend fun markAsReqCreatedIfNot(excelInfoId: String, creatorId: String): Boolean {
        val now = LocalDateTime.now()
        val updated = databaseClient.sql(
            """
            UPDATE tst_scm.rup_excel_info
            SET req_create_yn = true, req_create_dtime = :now, req_creator_id = :creatorId,
                updater = :creatorId, update_dtime = :now
            WHERE excel_info_id = :excelInfoId AND req_create_yn = false
            """.trimIndent()
        )
            .bind("now", now)
            .bind("creatorId", creatorId)
            .bind("excelInfoId", excelInfoId)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return updated > 0
    }
}
