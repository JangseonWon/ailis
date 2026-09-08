package com.idrsys.ailis.sales.adapter.repository.collection

import com.idrsys.ailis.sales.application.required.repository.collection.CollectionBillDetailHstRepository
import com.idrsys.ailis.sales.domain.model.CollectionBillDetailHst
import org.springframework.stereotype.Repository

@Repository
class CollectionBillDetailHstRepositoryImpl(
    private val collectionBillDetailHstDataRepository: CollectionBillDetailHstDataRepository
) : CollectionBillDetailHstRepository {

    override suspend fun save(hst: CollectionBillDetailHst): CollectionBillDetailHst {
        return collectionBillDetailHstDataRepository.save(hst)
    }
}
