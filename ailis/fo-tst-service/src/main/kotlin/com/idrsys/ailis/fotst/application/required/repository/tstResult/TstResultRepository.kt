package com.idrsys.ailis.fotst.application.required.repository.tstResult

import com.idrsys.ailis.fotst.domain.model.TstReport

interface TstResultRepository {
    suspend fun findById(id: String): TstReport?
}
