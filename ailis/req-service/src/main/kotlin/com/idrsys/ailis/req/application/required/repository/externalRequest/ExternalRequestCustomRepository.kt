package com.idrsys.ailis.req.application.required.repository.externalRequest

import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.query.PatientTstItemForStgInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import org.springframework.data.domain.Pageable
import java.time.LocalDate
import java.time.LocalDateTime

interface ExternalRequestCustomRepository {
    suspend fun findExternalApiRequest(custCd: String, tstReqDt: LocalDate, tstReqNo: Long): ExternalRequestInfo?
    suspend fun findCustTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Triple<String?, String?, String?>?
    suspend fun findExternalRequestDetail(custCd: String, custTstCd: String, custTstReqNo: String): ExternalRequestInfo?
    suspend fun findLatestByCustCdAndCustTstReqNo(custCd: String, custTstReqNo: String): ExternalRequestInfo?
    suspend fun findExternalRequestData(custCd: String, custTstCd: String, custTstReqNo: String): ExternalRequestInfo?
    suspend fun findExternalRequestDataByTstCd(custCd: String, tstCd: String, custTstReqNo: String): ExternalRequestInfo?
    suspend fun findExternalRequestDetailList(searchParam: ApiRequestSearchParam): List<ExternalRequestInfo>
    suspend fun countExternalRequestInfos(searchParam: ExternalRequestSearchParam): Long
    suspend fun countExternalRequestByCustCd(custCd: String): Int
    suspend fun findExternalRequestInfos(searchParam: ExternalRequestSearchParam, pageable: Pageable): List<ExternalRequestListInfo>
    suspend fun findExternalRequestInfosAll(searchParam: ExternalRequestSearchParam): List<ExternalRequestListInfo>
    suspend fun findExternalRequestByIds(ids: List<String>): List<ExternalRequestInfo>
    suspend fun updateRegistrationStatus(apiReqStgId: String, now: LocalDateTime): Int
    suspend fun deleteExternalRequestByCustCd(custCd: String, tstCd: String, tstReqNo: String): Int
    suspend fun updateReqCanYn(custCd: String, custTstCd: String, custTstReqNo: String): Int
    suspend fun findPatientWithTstItem(directAcctCd: String, directAcctBar: String, tstCd: String): PatientTstItemForStgInfo?

    /**
     * 동일 검체(custTstReqNo)의 활성 stg tstCd 목록 (아이템 diff 비교용).
     * req_can_yn = false (취소 아닌 건)만 반환.
     */
    suspend fun findActiveTstCdsByCustTstReqNo(custCd: String, custTstReqNo: String): Set<String>
}
