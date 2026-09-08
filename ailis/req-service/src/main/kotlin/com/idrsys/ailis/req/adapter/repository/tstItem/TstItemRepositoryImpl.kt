package com.idrsys.ailis.req.adapter.repository.tstItem

import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemRepository
import com.idrsys.ailis.req.domain.model.TstItem
import kotlinx.coroutines.flow.toList
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TstItemDataRepository : CoroutineCrudRepository<TstItem, String>

@Repository
class TstItemRepositoryImpl(
    private val tstItemDataRepository: TstItemDataRepository
) : TstItemRepository {
    override suspend fun save(tstItem: TstItem): TstItem {
        return tstItemDataRepository.save(tstItem)
    }

    override suspend fun saveAll(tstItems: List<TstItem>): List<TstItem> {
        return tstItemDataRepository.saveAll(tstItems).toList()
    }

    override suspend fun findById(id: String): TstItem? {
        return tstItemDataRepository.findById(id)
    }
}
