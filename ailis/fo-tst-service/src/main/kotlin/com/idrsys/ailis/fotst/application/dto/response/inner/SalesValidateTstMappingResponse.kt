package com.idrsys.ailis.fotst.application.dto.response.inner

data class SalesCustTstCdMapping(
    val custTstCd: String,
    val tstCd: String?
)

data class SalesValidateTstMappingResponse(
    val invalidCodes: List<String?>,
    val mappings: List<SalesCustTstCdMapping> = emptyList()
)
