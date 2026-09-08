package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstItemSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestConfirmCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestUpdateCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoPatientListResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstItemListResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstItemSummaryResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstRequestDetailResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TstRequestUseCase {
    suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestSaveResponse

    suspend fun saveFoTstRequest(
        command: FoTstRequestSaveCommand,
        directAcctCd: String,
        creator: String,
        frgnAcctYn: Boolean = false
    ): TstRequestSaveResponse

    suspend fun getPatientPage(
        searchParam: FoPatientSearchParam,
        pageable: Pageable
    ): Page<FoPatientListResponse>

    suspend fun getFoTstRequestDetail(patientId: String): FoTstRequestDetailResponse

    suspend fun updateFoTstRequest(
        patientId: String,
        command: FoTstRequestUpdateCommand,
        updater: String,
    )

    suspend fun confirmFoTstRequest(
        patientId: String,
        command: FoTstRequestConfirmCommand,
        updater: String,
    )

    suspend fun getTstItemList(searchParam: FoTstItemSearchParam): List<FoTstItemListResponse>

    suspend fun getTstItemSummary(searchParam: FoTstItemSearchParam): FoTstItemSummaryResponse

    suspend fun deleteFoTstRequests(patientIds: List<String>, updater: String)

    suspend fun deleteFoTstItems(tstItemIds: List<String>, updater: String)
}
