package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.domain.model.Menu
import kotlinx.coroutines.flow.Flow

interface MenuCustomRepository {
    fun findForTree(): Flow<Map<String, Any>>
    fun findMenuTreeByAuthCodes(authCodes: List<String>): Flow<Map<String, Any>>
    suspend fun findById(menuId: Long): Menu?
    fun findByIdWithDetails(menuId: Long): Flow<Map<String, Any>>
    fun findActiveByResourceId(resourceId: Long): Flow<Menu>
    suspend fun save(menu: Menu): Menu
}