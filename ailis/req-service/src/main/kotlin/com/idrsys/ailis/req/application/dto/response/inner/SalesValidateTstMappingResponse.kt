package com.idrsys.ailis.req.application.dto.response.inner

/**
 * 고객검사코드 매핑 일괄 유효성 검사 응답 (sales-service inner API)
 * @param invalidCodes 유효하지 않은 검사코드 목록 (매핑되지 않은 코드)
 */
data class SalesValidateTstMappingResponse(
    val invalidCodes: List<String?>
)
