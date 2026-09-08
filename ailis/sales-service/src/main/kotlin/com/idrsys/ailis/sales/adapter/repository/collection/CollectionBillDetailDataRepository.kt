package com.idrsys.ailis.sales.adapter.repository.collection

import com.idrsys.ailis.sales.domain.model.CollectionBillDetail
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface CollectionBillDetailDataRepository : CoroutineCrudRepository<CollectionBillDetail, String> {

    fun findByColbillId(colbillId: String): Flow<CollectionBillDetail>

    suspend fun deleteByColbillId(colbillId: String)
}
