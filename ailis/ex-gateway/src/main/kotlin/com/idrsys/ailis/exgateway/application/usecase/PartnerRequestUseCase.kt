package com.idrsys.ailis.exgateway.application.usecase

import com.idrsys.ailis.exgateway.application.dto.inner.ExternalRequestSearchParam
import com.idrsys.ailis.exgateway.application.dto.response.PartnerServiceResponse
import com.idrsys.ailis.exgateway.application.dto.response.RequestResponseBySeverance
import com.idrsys.ailis.exgateway.application.dto.response.RequestSearchResponseBySeverance
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter

interface PartnerRequestUseCase {
    suspend fun createRequest(
        acceptHeader: String,
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        sampleSerial: String,
        requestSerial: String,
        rawBody: String
    ): RequestResponseBySeverance

    suspend fun searchRequests(custCd: String, param: ExternalRequestSearchParam): List<RequestSearchResponseBySeverance?>

    suspend fun deleteRequest(custCd: String, sampleSerial: String, requestSerial: String)

    suspend fun searchServices(custCd: String): List<PartnerServiceResponse>

    suspend fun downloadReport(custCd: String, sample: String, service: String, file: String): Pair<String, ByteArray>
}