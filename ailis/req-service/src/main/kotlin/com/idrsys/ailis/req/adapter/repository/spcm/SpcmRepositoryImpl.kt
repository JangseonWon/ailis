package com.idrsys.ailis.req.adapter.repository.spcm

import com.idrsys.ailis.req.application.required.repository.spcm.SpcmRepository
import com.idrsys.ailis.req.domain.model.Spcm
import kotlinx.coroutines.flow.toList
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface SpcmDataRepository : CoroutineCrudRepository<Spcm, String>

@Repository
class SpcmRepositoryImpl(
    private val spcmDataRepository: SpcmDataRepository
) : SpcmRepository {
    override suspend fun save(spcm: Spcm): Spcm {
        return spcmDataRepository.save(spcm)
    }

    override suspend fun saveAll(spcms: List<Spcm>): List<Spcm> {
        return spcmDataRepository.saveAll(spcms).toList()
    }
}
