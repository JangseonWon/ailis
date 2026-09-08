package com.idrsys.ailis.fotst.application.required.repository.rbsTstItem

import com.idrsys.ailis.fotst.domain.model.RbsTstItem
import java.time.LocalDate

interface RbsTstItemRepository {
    suspend fun saveAll(items: List<RbsTstItem>): List<RbsTstItem>
    suspend fun deleteByRequest(tstReqDt: LocalDate, tstReqNo: Long)
    suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): List<RbsTstItem>
    suspend fun findByIds(tstItemIds: List<String>): List<RbsTstItem>
    suspend fun deleteByIds(tstItemIds: List<String>)
}
