package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.request.inner.SalesApprInfoCreateRequest
import com.idrsys.ailis.req.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustCdNmAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustCdNmResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustChargeResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustContactResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustTstCdResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesDirectAcctAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesPicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesValidateTstMappingResponse
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface SalesServicePort {
    suspend fun getMyCustList(
        accessToken: String,
        custCdNm: String? = null,
        bzoffiCd: String? = null,
        custCds: List<String>? = null
    ): List<SalesCustBasicResponse>?

    /**
     * 내 고객코드/명 자동완성 조회 (권한 기반 필터링)
     * @param accessToken JWT 토큰 (Cookie 헤더로 전달)
     */
    fun getMyCustCdNmAutoCompleteList(
        accessToken: String,
        custCdNm: String? = null
    ): Flow<SalesCustCdNmAutoCompleteResponse>

    // ========== 기존 메서드 (JWT 없이 호출) ==========

    suspend fun getCustList(
        custCdNm: String? = null,
        bzoffiCd: String? = null,
        custCds: List<String>? = null
    ): List<SalesCustBasicResponse>?

    suspend fun getSalsPicList(
        custCd: String? = null,
        empUserId: String? = null,
        empUserIds: List<String>? = null,
        custCds: List<String>? = null,
        salsTeamCd: String? = null
    ): List<SalesPicResponse>?

    suspend fun getSalsPicAutoCompleteList(
        empUserIdNm: String? = null,
    ): List<SalesPicResponse>?

    suspend fun getDirectAcctAutoCompleteList(
        directAcctCdNm: String? = null
    ): List<SalesDirectAcctAutoCompleteResponse>?

    /**
     * 고객코드 + 고객검사코드로 내부 검사코드 조회
     * 엑셀 업로드 시 고객검사코드 → 내부검사코드 변환에 사용
     *
     * @param custCd 고객코드
     * @param custTstCd 고객검사코드
     * @return SalesCustTstCdResponse (tstCd는 nullable)
     */
    suspend fun getTstCdByCustTstCd(
        custCd: String,
        custTstCd: String
    ): SalesCustTstCdResponse?

    suspend fun getCustCharges(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<SalesCustChargeResponse>?

    suspend fun getInterfaceConfig(custCd: String): SalesExcelConfigResponse
    fun getExcelFields(custCd: String): Flow<SalesIfFieldInfoResponse>

    /**
     * 고객검사코드 매핑 일괄 유효성 검사
     * 엑셀 업로드 시 고객검사코드 목록의 유효성을 일괄 검증
     *
     * @param custCd 고객코드
     * @param tstCds 검증할 검사코드 목록
     * @return SalesValidateTstMappingResponse (invalidCodes: 유효하지 않은 코드 목록)
     */
    suspend fun validateCustTstMappings(
        custCd: String,
        tstCds: List<String>
    ): SalesValidateTstMappingResponse?

    /**
     * 고객코드 목록으로 연락처(담당자명·폰번호) 벌크 조회 - custCd당 최신 1건
     */
    suspend fun getCustContactsByCustCds(custCds: List<String>): List<SalesCustContactResponse>?

    /**
     * 고객코드 목록으로 고객 상세 정보 벌크 조회 (거래처별 품목별 매출 조회용)
     * @param custCds 고객코드 목록
     * @return Map<custCd, SalesCustCdNmResponse>
     */
    suspend fun getCustDetailsByCustCds(custCds: List<String>): Map<String, SalesCustCdNmResponse>?

    /**
     * (custCd, tstCd) 쌍 리스트로 고객검사코드(custTstCd) 벌크 조회 (거래처별 품목별 매출 조회용)
     * @param pairs custCd + tstCd 쌍 목록
     * @return 매핑 결과 리스트
     */
    suspend fun getCustTstCdBulk(pairs: List<Pair<String, String>>): List<SalesCustTstCdResponse>?

    // ========== 결재정보 API ==========

    /**
     * 결재정보번호 시퀀스 발급
     */
    suspend fun getNextApprInfoNo(): Long

    /**
     * 결재라인 일괄 저장
     */
    suspend fun saveApprInfos(apprInfos: List<SalesApprInfoCreateRequest>)

    /**
     * 결재라인 삭제 (apprInfoNo로 전체 삭제)
     */
    suspend fun deleteApprInfoByNo(apprInfoNo: Long)

    /**
     * 결재정보번호 + 결재순번으로 결재자 userId 조회
     * @param apprInfoNo 결재정보번호
     * @param apprSeq 결재순번
     * @return 결재자 userId (apprPersonEmpNo), 없으면 null
     */
    suspend fun findApproverByApprInfoNoAndSeq(apprInfoNo: Long, apprSeq: Int): String?

    /**
     * 내 결재 필터용 appr_info_no 목록 조회
     * @param userId 사용자 ID
     * @param apprDocTypeCds 결재문서유형코드 목록 (예: APDC_ET, APDC_CN)
     * @return appr_info_no 목록
     */
    suspend fun findMyApprovalInfoNos(userId: String, apprDocTypeCds: List<String>): List<Long>

    /**
     * 결재선 승인 처리 (APST_W → APST_C)
     * @param apprInfoNo 결재정보번호
     * @param apprSeq 결재순번
     * @param apprMemo 결재메모
     * @param userId 승인자 ID
     */
    suspend fun approveApprInfo(apprInfoNo: Long, apprSeq: Int, apprMemo: String?, userId: String)

    /**
     * 다음 결재자 존재 여부 확인
     * @param apprInfoNo 결재정보번호
     * @param currentSeq 현재 결재순번
     * @return 다음 결재자가 있으면 true
     */
    suspend fun hasNextApprover(apprInfoNo: Long, currentSeq: Int): Boolean
}
