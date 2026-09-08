package com.idrsys.ailis.req.adapter.repository.tstAmend

import com.idrsys.ailis.req.application.required.repository.tstAmend.TstAmendRepository
import com.idrsys.ailis.req.domain.model.TstAmend
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TstAmendDataRepository : CoroutineCrudRepository<TstAmend, String>

@Repository
class TstAmendRepositoryImpl(
    private val tstAmendDataRepository: TstAmendDataRepository
) : TstAmendRepository {

    override suspend fun save(amend: TstAmend): TstAmend {
        return tstAmendDataRepository.save(amend)
    }

    override suspend fun findById(id: String): TstAmend? {
        return tstAmendDataRepository.findById(id)
    }
}
