package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.custItemSales.CustItemSalesSearchParam
import com.idrsys.ailis.req.application.dto.response.CustItemSalesExcelResponse
import com.idrsys.ailis.req.application.dto.response.CustItemSalesResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface CustItemSalesUseCase {
    suspend fun searchCustItemSales(
        searchParam: CustItemSalesSearchParam,
        pageable: Pageable,
    ): Page<CustItemSalesResponse>

    fun downloadExcel(searchParam: CustItemSalesSearchParam): Flow<DataBuffer>
}
