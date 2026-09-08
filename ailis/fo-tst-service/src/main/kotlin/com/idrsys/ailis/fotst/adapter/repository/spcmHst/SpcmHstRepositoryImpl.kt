package com.idrsys.ailis.fotst.adapter.repository.spcmHst

import com.idrsys.ailis.fotst.application.required.repository.spcmHst.SpcmHstRepository
import com.idrsys.ailis.fotst.domain.model.SpcmHst
import kotlinx.coroutines.flow.toList
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface SpcmHstDataRepository : CoroutineCrudRepository<SpcmHst, String>

@Repository
class SpcmHstRepositoryImpl(
    private val spcmHstDataRepository: SpcmHstDataRepository
) : SpcmHstRepository {

    override suspend fun saveAll(spcmHsts: List<SpcmHst>): List<SpcmHst> {
        return spcmHstDataRepository.saveAll(spcmHsts).toList()
    }
}
