package com.idrsys.ailis.req.application.required.repository.refItem

import com.idrsys.ailis.req.domain.model.RefItem

interface RefItemRepository {
    suspend fun save(refItem: RefItem): RefItem
    suspend fun saveAll(refItems: List<RefItem>): List<RefItem>
}
