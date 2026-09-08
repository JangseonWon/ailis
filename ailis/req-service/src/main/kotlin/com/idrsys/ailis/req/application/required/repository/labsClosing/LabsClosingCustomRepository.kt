package com.idrsys.ailis.req.application.required.repository.labsClosing

import com.idrsys.ailis.req.application.dto.query.LabsApiItem
import com.idrsys.ailis.req.application.dto.query.LabsClosingDetailInfo
import com.idrsys.ailis.req.application.dto.query.LabsClosingSummaryInfo
import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsClosingSearchParam
import org.springframework.data.domain.Pageable

interface LabsClosingCustomRepository {

    suspend fun findSummaryList(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): List<LabsClosingSummaryInfo>

    suspend fun countSummary(searchParam: LabsClosingSearchParam): Long

    suspend fun findDetailList(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): List<LabsClosingDetailInfo>

    suspend fun countDetail(searchParam: LabsClosingSearchParam): Long

    suspend fun updateLabsDataSingle(item: LabsApiItem): Int
}
