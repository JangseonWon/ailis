package com.idrsys.ailis.req.application.required.repository.tstItem

import com.idrsys.ailis.req.domain.model.TstItem

interface TstItemRepository {
    suspend fun save(tstItem: TstItem): TstItem
    suspend fun saveAll(tstItems: List<TstItem>): List<TstItem>
    suspend fun findById(id: String): TstItem?
}
