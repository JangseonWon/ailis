package com.idrsys.ailis.sales.adapter.repository.collection

import com.idrsys.ailis.sales.adapter.persistence.mapper.toCollectionBillDetailResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionBillDetailResponse
import com.idrsys.ailis.sales.application.required.repository.collection.CollectionBillDetailRepository
import com.idrsys.ailis.sales.domain.model.CollectionBillDetail
import com.idrsys.ailis.sales.generated.jooq.SalesScm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class CollectionBillDetailRepositoryImpl(
    private val collectionBillDetailDataRepository: CollectionBillDetailDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : CollectionBillDetailRepository {

    override suspend fun save(detail: CollectionBillDetail): CollectionBillDetail {
        return collectionBillDetailDataRepository.save(detail)
    }

    override suspend fun findById(id: String): CollectionBillDetail? {
        return collectionBillDetailDataRepository.findById(id)
    }

    override suspend fun delete(detail: CollectionBillDetail) {
        collectionBillDetailDataRepository.delete(detail)
    }

    override fun findByColbillId(colbillId: String): Flow<CollectionBillDetail> {
        return collectionBillDetailDataRepository.findByColbillId(colbillId)
    }

    override suspend fun deleteByColbillId(colbillId: String) {
        collectionBillDetailDataRepository.deleteByColbillId(colbillId)
    }

    /**
     * Find detail rows joined with cust_mst for one or more colbills.
     * IN clause uses DSL.inline() per project rule (R2DBC cannot expand list bind params).
     */
    override fun findDetailsWithCustNm(colbillIds: List<String>): Flow<CollectionBillDetailResponse> {
        val cd = SalesScm.SALES_SCM.SBL_COLBILL_DETAIL
        val cm = SalesScm.SALES_SCM.SCS_CUST_MST

        val query = dslContext
            .select(
                cd.COLBILL_DETAIL_ID,
                cd.COLBILL_ID,
                cd.CUST_CD,
                cm.CUST_NM,
                cd.PAY_AMT,
                cd.REMARK,
            )
            .from(cd)
            .leftJoin(cm).on(cd.CUST_CD.eq(cm.CUST_CD))
            .where(cd.COLBILL_ID.`in`(colbillIds.map { DSL.inline(it) }))
            .orderBy(cd.COLBILL_ID, cd.CREATE_DTIME)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toCollectionBillDetailResponse() }.all().asFlow()
    }
}
