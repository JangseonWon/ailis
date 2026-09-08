package com.idrsys.ailis.req.application.required.repository.tstReport

import com.idrsys.ailis.req.domain.model.TstReportHst

interface TstReportHstRepository {
    suspend fun insert(hst: TstReportHst)
}
