package com.idrsys.ailis.req.adapter.repository.tstTrn

import com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnRepository
import com.idrsys.ailis.req.domain.model.TstTrn
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TstTrnDataRepository : CoroutineCrudRepository<TstTrn, String>

@Repository
class TstTrnRepositoryImpl(
    private val tstTrnDataRepository: TstTrnDataRepository
) : TstTrnRepository {
    override suspend fun save(tstTrn: TstTrn): TstTrn {
        return tstTrnDataRepository.save(tstTrn)
    }
}
