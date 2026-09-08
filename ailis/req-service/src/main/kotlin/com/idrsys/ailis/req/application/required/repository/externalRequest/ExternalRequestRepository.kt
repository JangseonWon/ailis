package com.idrsys.ailis.req.application.required.repository.externalRequest

import com.idrsys.ailis.req.domain.model.ExternalRequestInfo

interface ExternalRequestRepository {
    suspend fun save(externalRequest: ExternalRequestInfo): ExternalRequestInfo
}