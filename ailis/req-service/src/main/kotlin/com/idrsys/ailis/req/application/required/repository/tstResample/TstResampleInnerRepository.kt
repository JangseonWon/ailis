package com.idrsys.ailis.req.application.required.repository.tstResample

import com.idrsys.ailis.req.application.dto.query.TstResampleInfo
import com.idrsys.ailis.req.application.dto.request.tstResample.TstResampleUpsertCommand
import java.time.LocalDate

/**
 * tst_scm.rbs_tst_resample 저장소 (LIMS 유입 전용)
 */
interface TstResampleInnerRepository {
    suspend fun findByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstResampleInfo?

    /**
     * 유니크 키(tstReqDt, tstReqNo, tstCd) 기준 upsert.
     * 같은 키로 다시 들어오면 사유코드·요청일시를 최신 값으로 덮어쓴다 (LIMS 재전송 멱등).
     */
    suspend fun upsert(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, command: TstResampleUpsertCommand): TstResampleInfo
}
