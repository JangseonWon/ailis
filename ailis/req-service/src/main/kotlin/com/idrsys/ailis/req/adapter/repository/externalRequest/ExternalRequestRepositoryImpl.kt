package com.idrsys.ailis.req.adapter.repository.externalRequest

import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRepository
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ExternalInfoRepository : CoroutineCrudRepository<ExternalRequestInfo, String>

@Repository
class ExternalRequestRepository(
    private val externalInfoRepository: ExternalInfoRepository
) : ExternalRequestRepository{
    override suspend fun save(externalRequest: ExternalRequestInfo): ExternalRequestInfo {
        return externalInfoRepository.save(externalRequest)
    }
}