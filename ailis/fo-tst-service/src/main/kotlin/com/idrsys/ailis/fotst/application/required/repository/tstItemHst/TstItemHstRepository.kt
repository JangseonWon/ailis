package com.idrsys.ailis.fotst.application.required.repository.tstItemHst

import com.idrsys.ailis.fotst.domain.model.TstItemHst

interface TstItemHstRepository {
    suspend fun saveAll(items: List<TstItemHst>): List<TstItemHst>
}
