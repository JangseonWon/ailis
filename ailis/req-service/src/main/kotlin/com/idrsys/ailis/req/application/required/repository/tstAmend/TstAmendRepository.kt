package com.idrsys.ailis.req.application.required.repository.tstAmend

import com.idrsys.ailis.req.domain.model.TstAmend

interface TstAmendRepository {
    suspend fun save(amend: TstAmend): TstAmend
    suspend fun findById(id: String): TstAmend?
}
