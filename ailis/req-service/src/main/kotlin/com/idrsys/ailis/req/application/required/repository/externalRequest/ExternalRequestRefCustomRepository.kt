package com.idrsys.ailis.req.application.required.repository.externalRequest

import com.idrsys.ailis.req.application.dto.payload.Extensions
import com.idrsys.ailis.req.domain.model.ExternalReferenceInfo

interface ExternalRequestRefCustomRepository {
    suspend fun saveExtensions(custCd: String, custTstReqNo: String, extensions: List<Extensions>): List<ExternalReferenceInfo>

    suspend fun deleteExtensions(custCd: String, custTstReqNo: String): Long

    suspend fun findExtensions(custCd: String, custTstReqNo: String): List<ExternalReferenceInfo>
}