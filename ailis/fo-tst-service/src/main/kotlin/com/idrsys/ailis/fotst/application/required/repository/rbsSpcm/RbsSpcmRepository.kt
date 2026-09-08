package com.idrsys.ailis.fotst.application.required.repository.rbsSpcm

import com.idrsys.ailis.fotst.domain.model.RbsSpcm
import java.time.LocalDate

interface RbsSpcmRepository {
    suspend fun saveAll(spcms: List<RbsSpcm>): List<RbsSpcm>
    suspend fun deleteByRequest(tstReqDt: LocalDate, tstReqNo: Long)
    suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): List<RbsSpcm>
}
