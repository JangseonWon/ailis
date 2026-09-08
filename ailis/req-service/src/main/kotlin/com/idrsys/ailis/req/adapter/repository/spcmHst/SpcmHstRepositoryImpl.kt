package com.idrsys.ailis.req.adapter.repository.spcmHst

import com.idrsys.ailis.req.application.required.repository.spcm.SpcmHstRepository
import com.idrsys.ailis.req.domain.model.SpcmHst
import kotlinx.coroutines.flow.collect
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface SpcmHstDataRepository : CoroutineCrudRepository<SpcmHst, String>

@Repository
class SpcmHstRepositoryImpl(
    private val spcmHstDataRepository: SpcmHstDataRepository
) : SpcmHstRepository {
    override suspend fun save(spcmHst: SpcmHst): SpcmHst {
        return spcmHstDataRepository.save(spcmHst)
    }

    override suspend fun saveAll(spcmHsts: List<SpcmHst>) {
        spcmHstDataRepository.saveAll(spcmHsts).collect()
    }
}
