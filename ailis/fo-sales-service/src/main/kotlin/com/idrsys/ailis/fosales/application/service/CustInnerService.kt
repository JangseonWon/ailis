package com.idrsys.ailis.fosales.application.service

import com.idrsys.ailis.fosales.application.dto.inner.CustBasicInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustChargeInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustTstCdInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.ExcelConfigInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.IfFieldInfoInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.ValidateTstMappingInnerResponse
import com.idrsys.ailis.fosales.application.required.repository.CustInnerRepository
import kotlinx.coroutines.flow.Flow
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class CustInnerService(
    private val custInnerRepository: CustInnerRepository
) {

    suspend fun getCustList(
        custCdNm: String?,
        bzoffiCd: String?,
        custCds: List<String>?
    ): List<CustBasicInnerResponse> {
        return custInnerRepository.findCustList(custCdNm, bzoffiCd, custCds)
    }

    suspend fun getTstCdByCustTstCd(
        custCd: String,
        custTstCd: String
    ): CustTstCdInnerResponse? {
        return custInnerRepository.findTstCdByCustCdAndCustTstCd(custCd, custTstCd)
    }

    suspend fun getInterfaceConfig(custCd: String): ExcelConfigInnerResponse? {
        return custInnerRepository.findInterfaceConfigByCustCd(custCd)
    }

    fun getExcelFields(custCd: String): Flow<IfFieldInfoInnerResponse> {
        return custInnerRepository.findExcelFieldsByCustCd(custCd)
    }

    suspend fun validateCustTstMappings(
        custCd: String,
        tstCds: List<String>
    ): ValidateTstMappingInnerResponse {
        val mappings = custInnerRepository.findExistingTstCdsByCustCd(custCd, tstCds)
        val existingCodes = mappings.map { it.custTstCd }
        val invalidCodes = tstCds.filter { it !in existingCodes }
        return ValidateTstMappingInnerResponse(invalidCodes = invalidCodes, mappings = mappings)
    }

    suspend fun getPossTstItems(custCd: String): List<String> {
        return custInnerRepository.findPossTstItemsByCustCd(custCd)
    }

    suspend fun getCustTstCdListByTstCds(
        custCd: String,
        tstCds: List<String>
    ): List<CustTstCdInnerResponse> {
        return custInnerRepository.findCustTstCdListByTstCds(custCd, tstCds)
    }

    suspend fun getLabsMappings(keyword: String?): List<CustTstCdInnerResponse> {
        return custInnerRepository.findLabsMappings(keyword)
    }

    suspend fun getCustCharges(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<CustChargeInnerResponse> {
        return custInnerRepository.findCustChargesByConditions(custCds, tstCds, startDt, endDt)
    }
}
