package com.idrsys.ailis.fotst.application.required.external

import com.idrsys.ailis.fotst.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.fotst.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesCustChargeResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesCustTstCdResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesDirectAcctAutoCompleteResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesPicResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesValidateTstMappingResponse
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface SalesServicePort {
    suspend fun getCustList(
        custCdNm: String? = null,
        bzoffiCd: String? = null,
        custCds: List<String>? = null
    ): List<SalesCustBasicResponse>?

    suspend fun getSalsPicList(
        empUserId: String? = null,
        empUserIds: List<String>? = null,
        custCds: List<String>? = null
    ): List<SalesPicResponse>?

    suspend fun getSalsPicAutoCompleteList(
        empUserIdNm: String? = null,
    ): List<SalesPicResponse>?

    suspend fun getDirectAcctAutoCompleteList(
        directAcctCdNm: String? = null
    ): List<SalesDirectAcctAutoCompleteResponse>?

    suspend fun getTstCdByCustTstCd(
        custCd: String,
        custTstCd: String
    ): SalesCustTstCdResponse?

    suspend fun getInterfaceConfig(custCd: String): SalesExcelConfigResponse

    fun getExcelFields(custCd: String): Flow<SalesIfFieldInfoResponse>

    suspend fun validateCustTstMappings(
        custCd: String,
        tstCds: List<String>
    ): SalesValidateTstMappingResponse?

    suspend fun getCustPossTstItems(custCd: String): List<String>?

    suspend fun getCustCharges(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<SalesCustChargeResponse>?

    suspend fun getCustTstCdsByInternalCodes(
        custCd: String,
        tstCds: List<String>
    ): List<SalesCustTstCdResponse>?

    suspend fun getLabsMappings(keyword: String?): List<SalesCustTstCdResponse>
}
