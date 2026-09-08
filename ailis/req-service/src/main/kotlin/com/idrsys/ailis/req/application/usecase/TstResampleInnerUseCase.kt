package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstResample.TstResampleUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstResampleResponse
import java.time.LocalDate

/**
 * LIMS 리샘플(검체 재채취) 요청 Inner 유스케이스
 */
interface TstResampleInnerUseCase {
    /** 리샘플 요청 단건 조회. 없으면 null */
    suspend fun getResample(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstResampleResponse?

    /**
     * 리샘플 요청 등록/갱신 (멱등).
     * @throws IllegalArgumentException 사유코드가 유효하지 않거나, 검사항목이 없거나, 취소된 검사항목인 경우 (400)
     * @throws IllegalStateException 사유코드 목록 조회(base-service)에 실패한 경우 (500, LIMS 재시도 대상)
     */
    suspend fun upsertResample(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstResampleUpsertCommand
    ): TstResampleResponse
}
