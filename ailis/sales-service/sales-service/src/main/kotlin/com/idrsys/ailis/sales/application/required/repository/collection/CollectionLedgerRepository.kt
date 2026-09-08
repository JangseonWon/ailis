package com.idrsys.ailis.sales.application.required.repository.collection

import com.idrsys.ailis.sales.application.dto.response.CollectionLedgerTransaction
import com.idrsys.ailis.sales.domain.model.CollectionLedger
import kotlinx.coroutines.flow.Flow

/**
 * Collection Ledger Repository (Port Interface)
 */
interface CollectionLedgerRepository {
    suspend fun save(collectionLedger: CollectionLedger): CollectionLedger
    suspend fun findById(id: String): CollectionLedger?
    suspend fun delete(collectionLedger: CollectionLedger)
    fun findByCustCdOrderByColbillDtAsc(
        custCd: String,
    ): Flow<CollectionLedger>
    fun findLedgerTransactionsWithBalance(custCds: List<String>, rprsCustCd: String): Flow<CollectionLedgerTransaction>

    /**
     * 수금 원장(div=1) 행만 조회 — custCd별, 날짜별 합산.
     * 잔액(balance)은 포함되지 않으며, 서비스 레이어에서 Kotlin으로 계산한다.
     * custNm / isRprs 역시 서비스 레이어에서 채운다.
     */
    suspend fun findCollectionTransactionRows(custCds: List<String>): List<CollectionLedgerTransaction>
}
