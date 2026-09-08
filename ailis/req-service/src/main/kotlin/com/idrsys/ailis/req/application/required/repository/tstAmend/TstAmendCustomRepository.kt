package com.idrsys.ailis.req.application.required.repository.tstAmend

import com.idrsys.ailis.req.application.dto.query.TstAmendInfo
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendSearchParam
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstAmendCustomRepository {

    /**
     * 의뢰(tst_req_dt, tst_req_no) + 상태로 amend 조회.
     * REJECTED/PENDING 기존 존재 여부 확인용.
     */
    suspend fun findByReqAndStatus(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        amendStatCd: String,
    ): TstAmendInfo?

    /**
     * PENDING amend UPSERT (ON CONFLICT DO UPDATE).
     * @return true = INSERT (최초), false = UPDATE (재전송)
     */
    suspend fun upsertPending(
        amendId: String,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        custCd: String,
        custTstReqNo: String,
        custTstCd: String,
        contentSignature: String,
        patchPayload: String,
        creator: String,
    ): Boolean

    /** 목록 조회 (페이징) */
    suspend fun findList(searchParam: TstAmendSearchParam, pageable: Pageable): List<TstAmendInfo>

    /** 목록 카운트 */
    suspend fun countList(searchParam: TstAmendSearchParam): Long

    /** 단건 상세 조회 */
    suspend fun findDetail(amendId: String): TstAmendInfo?
}
