package com.idrsys.ailis.req.application.dto.response.inner

// 고객 기본정보 (내부 서비스용 - 최소한의 데이터만)
data class SalesCustBasicResponse(
    val custCd: String,     // 고객코드
    val directAcctCd: String?, // 직접거래처코드
    val custNm: String,     // 고객명
    val custDivCd: String? = null, // 고객구분코드 (직접거래처여부: CSDV_DA=직접거래처 / CSDV_RA=재수탁거래처)
    val telNo: String?,      // 전화번호
    val branchCd: String?,   // 지점코드
    val bzoffiCd: String?   // 영업소코드
)

// 고객 벌크 상세 조회 응답 (거래처별 품목별 매출 조회용)
data class SalesCustCdNmResponse(
    val custMstId: String?,
    val custCd: String?,
    val custNm: String?,
    val custTypeCd: String?,
    val bizrno: String?,
    val bzoffiCd: String?,
    val branchCd: String?,
)

// 직접거래처 자동완성 (내부 서비스용)
data class SalesDirectAcctAutoCompleteResponse(
    val directAcctCd: String?,
    val directAcctNm: String?
)

// 고객코드/명 자동완성 (내부 서비스용)
data class SalesCustCdNmAutoCompleteResponse(
    val custMstId: String,
    val custCd: String,
    val custNm: String
)

