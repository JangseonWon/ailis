package com.idrsys.ailis.req.adapter.repository.tstItemHst

import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstRepository
import com.idrsys.ailis.req.domain.model.TstItemHst
import kotlinx.coroutines.flow.collect
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TstItemHstDataRepository : CoroutineCrudRepository<TstItemHst, String>

@Repository
class TstItemHstRepositoryImpl(
    private val tstItemHstDataRepository: TstItemHstDataRepository
) : TstItemHstRepository {
    override suspend fun save(tstItemHst: TstItemHst): TstItemHst {
        return tstItemHstDataRepository.save(tstItemHst)
    }

    override suspend fun saveAll(tstItemHsts: List<TstItemHst>) {
        tstItemHstDataRepository.saveAll(tstItemHsts).collect()
    }
}
