package com.idrsys.ailis.req.adapter.repository.imedFileStg

import com.idrsys.ailis.req.application.dto.response.ImedFileStgResponse
import com.idrsys.ailis.req.application.required.repository.imedFileStg.ImedFileStgCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.ImedFileStg.IMED_FILE_STG
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class ImedFileStgCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ImedFileStgCustomRepository {

    override suspend fun findBySession(tstReqDtNo: String, transmissionId: String): ImedFileStgResponse? {
        val query = dslContext.select(
            IMED_FILE_STG.STG_ID,
            IMED_FILE_STG.TST_REQ_DT_NO,
            IMED_FILE_STG.TRANSMISSION_ID,
            IMED_FILE_STG.FILE_TYPE_CD,
            IMED_FILE_STG.ATCH_GRUP_ID
        )
            .from(IMED_FILE_STG)
            .where(IMED_FILE_STG.TST_REQ_DT_NO.eq(tstReqDtNo))
            .and(IMED_FILE_STG.TRANSMISSION_ID.eq(transmissionId))
            .orderBy(IMED_FILE_STG.CREATE_DTIME.desc())
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        return sql.map { row, _ ->
            ImedFileStgResponse(
                stgId = row.get("stg_id", String::class.java)!!,
                tstReqDtNo = row.get("tst_req_dt_no", String::class.java)!!,
                transmissionId = row.get("transmission_id", String::class.java)!!,
                fileTypeCd = row.get("file_type_cd", String::class.java)!!,
                atchGrupId = row.get("atch_grup_id", String::class.java)!!
            )
        }
            .one()
            .awaitSingleOrNull()
    }
}
