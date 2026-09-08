package com.idrsys.ailis.req.adapter.repository.externalRequest

import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestHstRepository
import com.idrsys.ailis.req.domain.model.ExternalRequestInfoHst
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ExternalInfoHstRepository : CoroutineCrudRepository<ExternalRequestInfoHst, String> {
    suspend fun deleteAllByApiReqStgId(apiReqStgId: String): Long
}

@Repository
class ExternalRequestHstRepositoryImpl(
    private val externalInfoHstRepository: ExternalInfoHstRepository
) : ExternalRequestHstRepository {
    override suspend fun save(externalRequestHst: ExternalRequestInfoHst): ExternalRequestInfoHst {
        return externalInfoHstRepository.save(externalRequestHst)
    }

    override suspend fun delete(apiReqStgId: String) {
        externalInfoHstRepository.deleteAllByApiReqStgId(apiReqStgId)
    }
}