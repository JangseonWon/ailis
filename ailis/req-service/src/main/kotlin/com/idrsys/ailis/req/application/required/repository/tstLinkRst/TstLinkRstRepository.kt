package com.idrsys.ailis.req.application.required.repository.tstLinkRst

import java.time.LocalDate
import java.time.LocalDateTime

interface TstLinkRstRepository {
    suspend fun upsert(
        tstLinkRstId: String,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        url: String,
        fileNm: String?,
        fileExt: String?,
        fileSize: Long?,
        creator: String,
        now: LocalDateTime
    )
    suspend fun deleteAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)
}
