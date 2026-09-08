package com.idrsys.ailis.fosales.application.dto.inner

data class CustTstCdMapping(
    val custTstCd: String,
    val tstCd: String?
)

data class ValidateTstMappingInnerResponse(
    val invalidCodes: List<String?>,
    val mappings: List<CustTstCdMapping> = emptyList()
)
