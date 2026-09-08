package com.idrsys.ailis.datacoll.application.required.external

import com.idrsys.ailis.datacoll.domain.model.lims.LimsApplyUpdateCommand
import com.idrsys.ailis.datacoll.domain.model.lims.LimsDraftItemInfo
import com.idrsys.ailis.datacoll.domain.model.lims.LimsFailLogSaveCommand
import com.idrsys.ailis.datacoll.domain.model.lims.LimsSendRule
import kotlinx.coroutines.flow.Flow

/**
 * req-service LIMS 관련 Inner API Port
 */
interface ReqLimsServicePort {
    /**
     * LIMS 미전송(LACD_DRAFT) 검사항목 목록 조회
     *
     * Endpoint: GET /api/inner/rbs/tst-items/lims-draft
     */
    fun getLimsDraftItems(tstReqDt: String? = null): Flow<LimsDraftItemInfo>

    /**
     * LIMS 적용 코드 벌크 업데이트 (LACD_SEND / LACD_FAIL)
     *
     * Endpoint: PATCH /api/inner/rbs/tst-items/lims-apply
     */
    suspend fun bulkUpdateLimsApplyCd(command: LimsApplyUpdateCommand)

    /**
     * LIMS 재전송 대상 검사항목 조회 (tstItemId 목록 기준)
     *
     * Endpoint: POST /api/inner/rbs/tst-items/lims-draft-by-ids
     */
    suspend fun getLimsDraftItemsByIds(tstItemIds: List<String>): List<LimsDraftItemInfo>

    /**
     * LIMS 전송 실패 로그 저장
     *
     * Endpoint: POST /api/inner/rbs/lims-fail-logs
     */
    suspend fun saveLimsFailLogs(commands: List<LimsFailLogSaveCommand>)

    /**
     * LIMS 전송 규칙 전체 조회 (배치 실행 시 캐시용)
     *
     * Endpoint: GET /api/inner/rbs/lims-send-rules
     */
    suspend fun getLimsSendRules(): List<LimsSendRule>
}
