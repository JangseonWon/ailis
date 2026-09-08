package com.idrsys.ailis.req.adapter.repository.limsFail

import com.idrsys.ailis.req.application.required.repository.limsFail.TbsLimsSendFailRepository
import com.idrsys.ailis.req.domain.model.TbsLimsSendFail
import kotlinx.coroutines.flow.collect
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TbsLimsSendFailDataRepository : CoroutineCrudRepository<TbsLimsSendFail, String>

@Repository
class TbsLimsSendFailRepositoryImpl(
    private val dataRepository: TbsLimsSendFailDataRepository
) : TbsLimsSendFailRepository {
    override suspend fun saveAll(fails: List<TbsLimsSendFail>) {
        if (fails.isEmpty()) return
        dataRepository.saveAll(fails).collect()
    }
}
