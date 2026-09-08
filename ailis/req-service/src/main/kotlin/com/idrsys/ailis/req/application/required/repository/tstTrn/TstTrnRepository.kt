package com.idrsys.ailis.req.application.required.repository.tstTrn

import com.idrsys.ailis.req.domain.model.TstTrn

interface TstTrnRepository {
    suspend fun save(tstTrn: TstTrn): TstTrn
}
