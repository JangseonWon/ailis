package com.idrsys.ailis.fotst.adapter.repository.tstTrn

import com.idrsys.ailis.fotst.application.required.repository.tstTrn.TstTrnRepository
import com.idrsys.ailis.fotst.domain.model.TstTrn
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
