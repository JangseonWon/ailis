package com.idrsys.ailis.req.adapter.repository.imedFileStg

import com.idrsys.ailis.req.application.required.repository.imedFileStg.ImedFileStgRepository
import com.idrsys.ailis.req.generated.jooq.tables.ImedFileStg.IMED_FILE_STG
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class ImedFileStgRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ImedFileStgRepository {

    override suspend fun upsert(
        stgId: String,
        tstReqDtNo: String,
        transmissionId: String,
        fileTypeCd: String,
        atchGrupId: String,
        creator: String
    ) {
        val query = dslContext.insertInto(IMED_FILE_STG)
            .set(IMED_FILE_STG.STG_ID, stgId)
            .set(IMED_FILE_STG.TST_REQ_DT_NO, tstReqDtNo)
            .set(IMED_FILE_STG.TRANSMISSION_ID, transmissionId)
            .set(IMED_FILE_STG.FILE_TYPE_CD, fileTypeCd)
            .set(IMED_FILE_STG.ATCH_GRUP_ID, atchGrupId)
            .set(IMED_FILE_STG.MAPPED_YN, false)
            .set(IMED_FILE_STG.CREATOR, creator)
            .set(IMED_FILE_STG.CREATE_DTIME, LocalDateTime.now())
            .onConflict(IMED_FILE_STG.TST_REQ_DT_NO, IMED_FILE_STG.TRANSMISSION_ID, IMED_FILE_STG.FILE_TYPE_CD)
            .doUpdate()
            .set(IMED_FILE_STG.ATCH_GRUP_ID, atchGrupId)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun updateMappedYn(tstReqDtNo: String, transmissionId: String, mappedYn: Boolean) {
        val query = dslContext.update(IMED_FILE_STG)
            .set(IMED_FILE_STG.MAPPED_YN, mappedYn)
            .where(IMED_FILE_STG.TST_REQ_DT_NO.eq(tstReqDtNo))
            .and(IMED_FILE_STG.TRANSMISSION_ID.eq(transmissionId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()
    }
}
