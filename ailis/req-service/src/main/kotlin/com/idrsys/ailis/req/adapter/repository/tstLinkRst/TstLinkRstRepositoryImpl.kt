package com.idrsys.ailis.req.adapter.repository.tstLinkRst

import com.idrsys.ailis.req.application.required.repository.tstLinkRst.TstLinkRstRepository
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstLinkRst.TBS_TST_LINK_RST
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
interface TstLinkRstDataRepository : CoroutineCrudRepository<com.idrsys.ailis.req.domain.model.TstLinkRst, String> {
    suspend fun deleteAllByTstReqDtAndTstReqNoAndTstCd(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)
}

@Repository
class TstLinkRstRepositoryImpl(
    private val tstLinkRstDataRepository: TstLinkRstDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstLinkRstRepository {

    override suspend fun upsert(
        tstLinkRstId: String,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        url: String,
        fileNm: String?,
        fileExt: String?,
        fileSize: Long?,
        creator: String,
        now: LocalDateTime
    ) {
        val query = dslContext.insertInto(TBS_TST_LINK_RST)
            .set(TBS_TST_LINK_RST.TST_LINK_RST_ID, tstLinkRstId)
            .set(TBS_TST_LINK_RST.TST_REQ_DT, tstReqDt)
            .set(TBS_TST_LINK_RST.TST_REQ_NO, tstReqNo)
            .set(TBS_TST_LINK_RST.TST_CD, tstCd)
            .set(TBS_TST_LINK_RST.URL, url)
            .set(TBS_TST_LINK_RST.FILE_NM, fileNm)
            .set(TBS_TST_LINK_RST.FILE_EXT, fileExt)
            .set(TBS_TST_LINK_RST.FILE_SIZE, fileSize)
            .set(TBS_TST_LINK_RST.CREATOR, creator)
            .set(TBS_TST_LINK_RST.CREATE_DTIME, now)
            .set(TBS_TST_LINK_RST.UPDATER, creator)
            .set(TBS_TST_LINK_RST.UPDATE_DTIME, now)
            .onConflict(TBS_TST_LINK_RST.TST_REQ_DT, TBS_TST_LINK_RST.TST_REQ_NO, TBS_TST_LINK_RST.TST_CD, TBS_TST_LINK_RST.URL)
            .doUpdate()
            .set(TBS_TST_LINK_RST.FILE_NM, fileNm)
            .set(TBS_TST_LINK_RST.FILE_EXT, fileExt)
            .set(TBS_TST_LINK_RST.FILE_SIZE, fileSize)
            .set(TBS_TST_LINK_RST.UPDATER, creator)
            .set(TBS_TST_LINK_RST.UPDATE_DTIME, now)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun deleteAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) {
        tstLinkRstDataRepository.deleteAllByTstReqDtAndTstReqNoAndTstCd(tstReqDt, tstReqNo, tstCd)
    }
}
