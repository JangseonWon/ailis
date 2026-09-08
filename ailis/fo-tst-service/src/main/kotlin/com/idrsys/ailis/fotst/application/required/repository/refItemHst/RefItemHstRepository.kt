package com.idrsys.ailis.fotst.application.required.repository.refItemHst

import com.idrsys.ailis.fotst.domain.model.RefItemHst

interface RefItemHstRepository {
    suspend fun saveAll(refItemHsts: List<RefItemHst>): List<RefItemHst>
}
