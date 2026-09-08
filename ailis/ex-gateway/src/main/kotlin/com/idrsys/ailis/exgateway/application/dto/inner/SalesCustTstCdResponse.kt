package com.idrsys.ailis.exgateway.application.dto.inner

/**
 * sales-service의 고객검사코드 매핑 Inner API 응답 DTO
 * 엑셀 업로드 시 고객검사코드 → 내부검사코드 변환에 사용
 */
data class SalesCustTstCdResponse(
    val custCd: String? = null,
    val custTstCd: String? = null,
    val tstCd: String? = null
)
