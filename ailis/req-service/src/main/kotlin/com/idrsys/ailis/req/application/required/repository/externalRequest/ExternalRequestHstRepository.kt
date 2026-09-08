package com.idrsys.ailis.req.application.required.repository.externalRequest

import com.idrsys.ailis.req.domain.model.ExternalRequestInfoHst

interface ExternalRequestHstRepository {
    suspend fun save(externalRequestHst: ExternalRequestInfoHst): ExternalRequestInfoHst
    suspend fun delete(apiReqStgId: String)
}