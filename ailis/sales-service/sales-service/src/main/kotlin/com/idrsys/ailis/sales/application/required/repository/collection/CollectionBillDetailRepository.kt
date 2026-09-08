package com.idrsys.ailis.sales.application.required.repository.collection

import com.idrsys.ailis.sales.application.dto.response.CollectionBillDetailResponse
import com.idrsys.ailis.sales.domain.model.CollectionBillDetail
import kotlinx.coroutines.flow.Flow

interface CollectionBillDetailRepository {
    suspend fun save(detail: CollectionBillDetail): CollectionBillDetail
    suspend fun findById(id: String): CollectionBillDetail?
    suspend fun delete(detail: CollectionBillDetail)

    /**
     * Find all detail rows for a given colbill (used to snapshot before delete/replace)
     */
    fun findByColbillId(colbillId: String): Flow<CollectionBillDetail>

    /**
     * Delete all detail rows for a given colbill (used in wholesale-replace and master delete)
     */
    suspend fun deleteByColbillId(colbillId: String)

    /**
     * Find detail rows joined with cust_mst.cust_nm for one or more colbills.
     * Uses DSL.inline() for IN clause per project rule.
     */
    fun findDetailsWithCustNm(colbillIds: List<String>): Flow<CollectionBillDetailResponse>
}
