package com.idrsys.ailis.req.adapter.repository.excelReqInfo

import com.idrsys.ailis.req.adapter.persistence.mapper.toExcelInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toExcelReqInfoRowInfo
import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelReqInfoCustomRepository
import com.idrsys.ailis.req.domain.model.ExcelInfo
import com.idrsys.ailis.req.generated.jooq.tables.RupExcelInfo.RUP_EXCEL_INFO
import com.idrsys.ailis.req.generated.jooq.tables.RupExcelReqInfo.RUP_EXCEL_REQ_INFO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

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

    override fun findFilesByCustCd(custCd: String): Flow<ExcelInfo> {
        val query = dslContext.select()
            .from(RUP_EXCEL_INFO)
            .where(RUP_EXCEL_INFO.CUST_CD.eq(custCd))
            .orderBy(RUP_EXCEL_INFO.CREATE_DTIME.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExcelInfo() }
            .all()
            .asFlow()
    }
}
