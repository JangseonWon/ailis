package com.idrsys.ailis.exgateway.application.usecase

import com.idrsys.ailis.exgateway.application.dto.inner.InnerRequestSearchParam
import com.idrsys.ailis.exgateway.application.dto.request.RequestCommand
import com.idrsys.ailis.exgateway.application.dto.response.RequestResponse
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter

/**
 * 의뢰 CRUD UseCase
 */
interface RequestUseCase {

    /**
     * 의뢰 등록
     * @param labsServiceSerial 의료재단 검사 식별자
     * @param labsSampleSerial 의료재단 검체 식별자
     * @param command 등록 요청
     * @return 생성된 의뢰 정보
     */
    suspend fun createRequest(
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        labsServiceSerial: String,
        labsSampleSerial: String,
        request: RequestCommand,
        rawBody: String // 원문 데이터 추가
    ): RequestResponse

    /**
     * 의뢰 단건 조회
     * @param labsServiceSerial 의료재단 검사 식별자
     * @param labsSampleSerial 의료재단 검체 식별자
     * @return 의뢰 정보
     */
    suspend fun getRequest(clientInfo: ApiKeyAuthenticationFilter.ClientInfo, labsServiceSerial: String, labsSampleSerial: String): RequestResponse

    /**
     * 의뢰 검색
     * @param param 검색 조건
     * @return 의뢰 목록
     */
    suspend fun searchRequests(param: InnerRequestSearchParam): List<RequestResponse?>

    /**
     * 의뢰 수정
     * @param custCd 고객 마스터 식별자
     * @param labsServiceSerial 의료재단 검사 식별자
     * @param labsSampleSerial 의료재단 검체 식별자
     * @param command 수정 요청
     * @return 수정된 의뢰 정보
     */
    suspend fun updateRequest(
        custCd: String,
        labsServiceSerial: String,
        labsSampleSerial: String,
        request: RequestCommand,
        rawBody: String
    ): RequestResponse

    /**
     * 의뢰 삭제
     * @param custMstId 고객 마스터 식별자
     * @param labsServiceSerial 의료재단 검사 식별자
     * @param labsSampleSerial 의료재단 검체 식별자
     */
    suspend fun deleteRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String)
}
