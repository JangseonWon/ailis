package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.payload.SaveRequestByExternalRequestId
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestExcelResponse
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.dto.response.RequestResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface ExternalRequestTempUseCase {
    suspend fun getExternalRequestPage(searchParam: ExternalRequestSearchParam, pageable: Pageable): Page<ExternalRequestResponse>
    suspend fun getExternalRequestExcelList(searchParam: ExternalRequestSearchParam): List<ExternalRequestExcelResponse>

    suspend fun saveExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse

    suspend fun saveAndRegisterExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse

    suspend fun saveRequestByExternalRequest(stgIds: SaveRequestByExternalRequestId, adminId: String): List<ExternalRequestResponse>

    suspend fun updateExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse

    suspend fun updateAndRegisterExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse

    suspend fun deleteExternalRequest(custCd: String, custTstCd: String, custTstReqNo: String)

    suspend fun getExternalRequestDetail(custCd: String, tstCd: String, custTstReqNo: String): RequestResponse

    suspend fun getExternalRequestData(custCd: String, custTstCd: String, custTstReqNo: String, tstCd: String? = null): ExternalRequestResponse?

    suspend fun getExternalRequestDetailList(searchParam: ApiRequestSearchParam): List<RequestResponse>

    suspend fun getExternalRequestByCustCd(custCd: String): Int
    suspend fun getCustTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Triple<String?, String?, String?>?
}
