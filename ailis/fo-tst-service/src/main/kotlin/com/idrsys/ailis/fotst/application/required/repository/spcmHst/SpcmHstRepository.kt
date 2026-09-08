package com.idrsys.ailis.fotst.application.required.repository.spcmHst

import com.idrsys.ailis.fotst.domain.model.SpcmHst

interface SpcmHstRepository {
    suspend fun saveAll(spcmHsts: List<SpcmHst>): List<SpcmHst>
}
