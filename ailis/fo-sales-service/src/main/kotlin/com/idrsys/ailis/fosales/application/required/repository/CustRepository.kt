package com.idrsys.ailis.fosales.application.required.repository

import com.idrsys.ailis.fosales.application.dto.response.CustResponse
import com.idrsys.ailis.fosales.domain.model.Cust

interface CustRepository {
    suspend fun save(cust: Cust): Cust
    suspend fun findById(custMstId: String): Cust?
    suspend fun findByDirectAcctCd(directAcctCd: String): List<CustResponse>
    suspend fun existsByNmAndDirectAcct(custNm: String, directAcctCd: String): Boolean
    suspend fun generateNextCustCd(): String
}
