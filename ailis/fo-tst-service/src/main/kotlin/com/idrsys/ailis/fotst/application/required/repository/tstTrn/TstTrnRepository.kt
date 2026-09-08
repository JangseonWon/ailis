package com.idrsys.ailis.fotst.application.required.repository.tstTrn

import com.idrsys.ailis.fotst.domain.model.TstTrn

interface TstTrnRepository {
    suspend fun save(tstTrn: TstTrn): TstTrn
}
