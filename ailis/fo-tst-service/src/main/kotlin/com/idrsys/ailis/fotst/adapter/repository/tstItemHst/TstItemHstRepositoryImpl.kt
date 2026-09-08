package com.idrsys.ailis.fotst.adapter.repository.tstItemHst

import com.idrsys.ailis.fotst.application.required.repository.tstItemHst.TstItemHstRepository
import com.idrsys.ailis.fotst.domain.model.TstItemHst
import kotlinx.coroutines.flow.toList
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TstItemHstDataRepository : CoroutineCrudRepository<TstItemHst, String>

@Repository
class TstItemHstRepositoryImpl(
    private val tstItemHstDataRepository: TstItemHstDataRepository
) : TstItemHstRepository {

    override suspend fun saveAll(items: List<TstItemHst>): List<TstItemHst> {
        return tstItemHstDataRepository.saveAll(items).toList()
    }
}
