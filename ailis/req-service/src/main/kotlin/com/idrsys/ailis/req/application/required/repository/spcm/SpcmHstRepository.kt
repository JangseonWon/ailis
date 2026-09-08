package com.idrsys.ailis.req.application.required.repository.spcm

import com.idrsys.ailis.req.domain.model.SpcmHst

interface SpcmHstRepository {
    suspend fun save(spcmHst: SpcmHst): SpcmHst
    suspend fun saveAll(spcmHsts: List<SpcmHst>)
}