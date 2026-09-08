package com.idrsys.ailis.req.application.required.repository.tstItem

import com.idrsys.ailis.req.domain.model.TstItemHst

interface TstItemHstRepository {
    suspend fun save(tstItemHst: TstItemHst): TstItemHst
    suspend fun saveAll(tstItemHsts: List<TstItemHst>)
}