package com.idrsys.ailis.fosales.application.required.repository

import com.idrsys.ailis.fosales.application.dto.inner.CustBasicInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustChargeInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustTstCdInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustTstCdMapping
import com.idrsys.ailis.fosales.application.dto.inner.ExcelConfigInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.IfFieldInfoInnerResponse
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface CustInnerRepository {

    suspend fun findCustList(
        custCdNm: String?,
        bzoffiCd: String?,
        custCds: List<String>?
    ): List<CustBasicInnerResponse>

    suspend fun findTstCdByCustCdAndCustTstCd(
        custCd: String,
        custTstCd: String
    ): CustTstCdInnerResponse?

    suspend fun findInterfaceConfigByCustCd(custCd: String): ExcelConfigInnerResponse?

    fun findExcelFieldsByCustCd(custCd: String): Flow<IfFieldInfoInnerResponse>

    suspend fun findExistingTstCdsByCustCd(
        custCd: String,
        tstCds: List<String>
    ): List<CustTstCdMapping>

    suspend fun findPossTstItemsByCustCd(custCd: String): List<String>

    suspend fun findCustTstCdListByTstCds(custCd: String, tstCds: List<String>): List<CustTstCdInnerResponse>

    suspend fun findLabsMappings(keyword: String?): List<CustTstCdInnerResponse>

    suspend fun findCustChargesByConditions(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<CustChargeInnerResponse>
}
