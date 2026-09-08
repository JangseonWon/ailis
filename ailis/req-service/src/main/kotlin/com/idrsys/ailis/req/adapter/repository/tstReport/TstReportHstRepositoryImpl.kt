package com.idrsys.ailis.req.adapter.repository.tstReport

import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportHstRepository
import com.idrsys.ailis.req.domain.model.TstReportHst
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstReportHst.TBS_TST_REPORT_HST
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class TstReportHstRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstReportHstRepository {

    override suspend fun insert(hst: TstReportHst) {
        val id = hst.tstReportHstId ?: UUID.randomUUID().toString()

        val query = dslContext.insertInto(TBS_TST_REPORT_HST)
            .set(TBS_TST_REPORT_HST.TST_REPORT_HST_ID, id)
            .set(TBS_TST_REPORT_HST.HST_CD, hst.hstCd)
            .set(TBS_TST_REPORT_HST.HST_MEMO, hst.hstMemo)
            .set(TBS_TST_REPORT_HST.WORKER, hst.worker)
            .set(TBS_TST_REPORT_HST.WORK_DTIME, hst.workDtime)
            .set(TBS_TST_REPORT_HST.TST_REQ_DT, hst.tstReqDt)
            .set(TBS_TST_REPORT_HST.TST_REQ_NO, hst.tstReqNo)
            .set(TBS_TST_REPORT_HST.TST_CD, hst.tstCd)
            .set(TBS_TST_REPORT_HST.MEMO, hst.memo)
            .set(TBS_TST_REPORT_HST.LIMS_RCV_DTIME, hst.limsRcvDtime)
            .set(TBS_TST_REPORT_HST.RST_SHORT, hst.rstShort)
            .set(TBS_TST_REPORT_HST.RST_TXT, hst.rstTxt)
            .set(TBS_TST_REPORT_HST.ATCH_GRUP_ID, hst.atchGrupId)
            .set(TBS_TST_REPORT_HST.RST_URL, hst.rstUrl)
            .set(TBS_TST_REPORT_HST.DELIVERY_YN, hst.deliveryYn)
            .set(TBS_TST_REPORT_HST.DELIVERY_CD, hst.deliveryCd)
            .set(TBS_TST_REPORT_HST.DELIVERY_DTIME, hst.deliveryDtime)
            .set(TBS_TST_REPORT_HST.DELIVERER, hst.deliverer)
            .set(TBS_TST_REPORT_HST.CREATOR, hst.creator)
            .set(TBS_TST_REPORT_HST.CREATE_DTIME, hst.createDtime)
            .set(TBS_TST_REPORT_HST.UPDATER, hst.updater)
            .set(TBS_TST_REPORT_HST.UPDATE_DTIME, hst.updateDtime)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()
    }
}
