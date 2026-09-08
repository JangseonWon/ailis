package com.idrsys.ailis.tst.application.required.external

import com.idrsys.ailis.tst.application.dto.inner.CustCdNmResponse

interface SalesServicePort {
    /**
     * 고객 코드 목록으로 고객명 조회
     * @param custCds 고객 코드 목록
     * @return 고객 코드 -> 고객명 맵
     */
    suspend fun findCustNmByCustCd(custCds:List<String>): Map<String, CustCdNmResponse>

    /**
     * 고객코드/명 키워드로 후보 고객 코드 목록 조회 (LIKE 검색)
     * 거래처(직접거래처)/재수탁거래처 모두 cust_mst 테이블을 공유하므로 동일 API로 조회
     * @param custCdNm 고객코드/명 검색어
     * @return 일치하는 고객 코드 목록
     */
    suspend fun getCustCdsByCdNm(custCdNm: String): List<String>
}