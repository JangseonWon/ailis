package com.idrsys.ailis.sales.application.required.repository.collection

import com.idrsys.ailis.sales.domain.model.CollectionBillDetailHst

interface CollectionBillDetailHstRepository {
    suspend fun save(hst: CollectionBillDetailHst): CollectionBillDetailHst
}
