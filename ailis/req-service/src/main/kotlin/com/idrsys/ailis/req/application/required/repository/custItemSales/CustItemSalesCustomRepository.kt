package com.idrsys.ailis.req.application.required.repository.custItemSales

import com.idrsys.ailis.req.application.dto.query.CustItemSalesInfo
import org.jooq.Condition
import org.jooq.SortField
import org.springframework.data.domain.Pageable

interface CustItemSalesCustomRepository {
    suspend fun findCustItemSales(
        conditions: List<Condition>,
        pageable: Pageable,
        sortFields: List<SortField<*>>,
    ): List<CustItemSalesInfo>

    suspend fun countCustItemSales(conditions: List<Condition>): Long
}
