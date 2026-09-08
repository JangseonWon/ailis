package com.idrsys.ailis.fotst.adapter.repository.excelReqInfo

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toExcelInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelReqInfoCustomRepository
import com.idrsys.ailis.fotst.domain.model.ExcelInfo
import com.idrsys.ailis.fotst.generated.jooq.tables.RupExcelInfo.RUP_EXCEL_INFO
import com.idrsys.ailis.fotst.generated.jooq.tables.RupExcelReqInfo.RUP_EXCEL_REQ_INFO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class ExcelReqInfoCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ExcelReqInfoCustomRepository {

    override suspend fun findRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo> {
        val query = dslContext.select()
            .from(RUP_EXCEL_REQ_INFO)
            .where(RUP_EXCEL_REQ_INFO.EXCEL_INFO_ID.eq(excelInfoId))
            .orderBy(RUP_EXCEL_REQ_INFO.ROW_NO.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExcelReqInfoRowInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override fun findFilesByCustCd(custCd: String, reqCreateYn: Boolean?, fromDt: LocalDate?, toDt: LocalDate?): Flow<ExcelInfo> {
        var condition = RUP_EXCEL_INFO.CUST_CD.eq(custCd)
        if (reqCreateYn != null) condition = condition.and(RUP_EXCEL_INFO.REQ_CREATE_YN.eq(reqCreateYn))
        if (fromDt != null) condition = condition.and(RUP_EXCEL_INFO.CREATE_DTIME.greaterOrEqual(fromDt.atStartOfDay()))
        if (toDt != null) condition = condition.and(RUP_EXCEL_INFO.CREATE_DTIME.lessOrEqual(toDt.atTime(23, 59, 59)))

        val query = dslContext.select()
            .from(RUP_EXCEL_INFO)
            .where(condition)
            .orderBy(RUP_EXCEL_INFO.CREATE_DTIME.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExcelInfo() }
            .all()
            .asFlow()
    }
}
