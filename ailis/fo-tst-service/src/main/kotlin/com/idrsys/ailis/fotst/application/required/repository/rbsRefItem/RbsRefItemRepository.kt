package com.idrsys.ailis.fotst.application.required.repository.rbsRefItem

import com.idrsys.ailis.fotst.domain.model.RbsRefItem
import java.time.LocalDate

interface RbsRefItemRepository {
    suspend fun saveAll(refItems: List<RbsRefItem>): List<RbsRefItem>
    suspend fun deleteByRequest(tstReqDt: LocalDate, tstReqNo: Long)
    suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): List<RbsRefItem>
}
