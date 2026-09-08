package com.idrsys.ailis.req.application.required.repository.refItem

import com.idrsys.ailis.req.domain.model.RefItemHst

interface RefItemHstRepository {
    suspend fun save(refItemHst: RefItemHst): RefItemHst
    suspend fun saveAll(refItemHsts: List<RefItemHst>)
}