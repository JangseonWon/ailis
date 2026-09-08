package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.AtchFileRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID

/**
 * LabRegInfoFile (MSSQL) → base_scm.csy_atch_file (PG) + rbs_patient.atch_file_grup_id UPDATE
 *
 * 의뢰서/동의서 첨부파일 동기화.
 * file_type_cd = 'REQ_DOC' (LabRegFile의 'RST_DOC'과 구분)
 *
 * baselineTruncateTables 비어있음 — csy_atch_file은 LabRegFile과 공유 테이블이므로
 * TRUNCATE 대신 baselinePreCleanupSql로 REQ_DOC 레코드만 조건부 DELETE.
 */
@Component
class LabRegInfoFileSyncHandler(
    private val atchFileRepository: AtchFileRepository,
    private val lookup: PgLookupRepository,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "LabRegInfoFile"
    override val mssqlPkColumns = listOf("LabRegInfoFileID")
    override val targetSchema = "base_scm"
    override val targetTable = "csy_atch_file"
    override val pkColumns = listOf("atch_file_id")

    override val baselineTruncateTables: List<Pair<String, String>> = emptyList()

    override val baselinePreCleanupSql: List<String> = listOf(
        "DELETE FROM base_scm.csy_atch_file WHERE file_type_cd = 'REQ_DOC'"
    )

    override suspend fun upsert(row: Map<String, Any?>) {
        val atchFileId = row["LabRegInfoFileID"] as? String ?: return
        val tstReqDt   = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo   = (row["LabRegNo"] as? Number)?.toLong() ?: return
        val fileNm     = row["FileStorageName"] as? String ?: return
        val fileDisplayName = row["FileDisplayName"] as? String ?: fileNm
        val filePath   = row["FileStoragePath"] as? String
        val fileExt    = row["FileExt"] as? String ?: ""
        val fileSize   = (row["FileSize"] as? Number)?.toInt() ?: 0

        val createDtime = transformer.epochMillisToLocalDateTime(row["FileCreateTime"])
            ?: transformer.epochMillisToLocalDateTime(row["EditTime"])
        val editDtime  = transformer.epochMillisToLocalDateTime(row["EditTime"])
        val creator    = row["FileStorageSaveMemberID"] as? String

        // atch_grup_id: rbs_patient 기존 값 재사용 or 신규 UUID
        val existingGrupId = lookup.findPatientAtchGrupId(tstReqDt, tstReqNo)
        val atchGrupId = existingGrupId ?: UUID.randomUUID().toString().uppercase()

        atchFileRepository.upsert(
            atchFileId   = atchFileId,
            atchGrupId   = atchGrupId,
            filePath     = filePath,
            fileNm       = fileNm,
            originFileNm = fileDisplayName,
            fileExt      = fileExt,
            fileSize     = fileSize,
            mimeTypeCd   = mimeTypeFromExt(fileExt),
            creator      = creator ?: "CT MIG",
            createDtime  = createDtime,
            updater      = "CT MIG",
            updateDtime  = editDtime,
            fileTypeCd   = "REQ_DOC"
        )

        // rbs_patient.atch_file_grup_id 세팅 (NULL일 때만 UPDATE)
        if (existingGrupId == null) {
            lookup.updatePatientAtchGrupId(tstReqDt, tstReqNo, atchGrupId)
        }
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val atchFileId = row["LabRegInfoFileID"] as? String ?: return
        atchFileRepository.delete(atchFileId)
    }

    private fun mimeTypeFromExt(ext: String): String = when (ext.lowercase()) {
        "pdf"        -> "application/pdf"
        "jpg","jpeg" -> "image/jpeg"
        "png"        -> "image/png"
        "tif","tiff" -> "image/tiff"
        else         -> "application/octet-stream"
    }
}
