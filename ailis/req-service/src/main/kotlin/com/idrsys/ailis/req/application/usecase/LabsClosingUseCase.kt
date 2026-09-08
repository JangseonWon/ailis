package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsClosingSearchParam
import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsSyncCommand
import com.idrsys.ailis.req.application.dto.response.LabsClosingResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface LabsClosingUseCase {

    suspend fun getSummaryPage(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): Page<LabsClosingResponse.Summary>

    suspend fun getDetailPage(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): Page<LabsClosingResponse.Detail>

    suspend fun getSummaryExcelList(
        searchParam: LabsClosingSearchParam,
    ): List<LabsClosingResponse.SummaryExcel>

    suspend fun getDetailExcelList(
        searchParam: LabsClosingSearchParam,
    ): List<LabsClosingResponse.DetailExcel>

    fun syncLabsFlow(command: LabsSyncCommand): Flow<LabsClosingResponse.SyncProgress>
}
