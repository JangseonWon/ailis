package com.idrsys.ailis.exgateway.application.required.external

import com.idrsys.ailis.exgateway.application.dto.inner.*

/**
 * Sales Service Port - 거래처 CRUD를 위한 외부 서비스 포트
 */
interface SalesServicePort {

    suspend fun getCustDetail(custCd: String): CustResponse?

    suspend fun getTstCdByCustTstCd(custCd: String, custTstCd: String): SalesCustTstCdResponse?

    suspend fun getCustList(custCds: List<String>): List<SalesCustBasicResponse>?

    /**
     * 검사 정보 검색
     * @param param 검색 조건
     * @return 검사 정보 목록
     */
    suspend fun searchServices(param: InnerServiceSearchParam): List<InnerServiceResponse>

    /**
     * 거래처 등록
     * @param command 거래처 등록 커맨드
     * @return 생성된 거래처 정보
     */
    suspend fun createOrganization(command: CustRegisterWrapper): CustResponse?

    /**
     * 거래처 단건 조회
     * @param labsOrganizationSerial 의료재단 기관 식별자
     * @return 거래처 정보
     */
    suspend fun getOrganization(custCd: String): InnerOrganizationResponse

    /**
     * 거래처 검색
     * @param param 검색 조건
     * @return 거래처 목록
     */
    suspend fun searchOrganizations(param: InnerOrganizationSearchParam): List<InnerOrganizationResponse>

    /**
     * 거래처 삭제
     * @param labsOrganizationSerial 의료재단 기관 식별자
     * @return 삭제 성공 여부
     */
    suspend fun deleteOrganization(labsOrganizationSerial: String)

    /**
     * 외부 인증키 검증
     * @param authKey 외부 인증키
     * @return 인증키 검증 결과 (유효하지 않으면 null)
     */
    suspend fun validateAuthKey(authKey: String): InnerAuthKeyValidateResponse?
}
