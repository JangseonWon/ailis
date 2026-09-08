package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendConfirmCommand
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendRejectCommand
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.dto.response.NotiAction
import com.idrsys.ailis.req.application.dto.response.TstAmendDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstAmendListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TstAmendUseCase {

    /**
     * 마감 후 patch 수신 시 amend 처리 (@Transactional worker).
     * orchestrator가 호출하고 커밋 후 NotiAction 기반 알림 발송.
     */
    suspend fun processClosedAmend(
        stgInfo: ExternalRequestResponse,
        patchPayload: String,
    ): NotiAction?

    suspend fun confirmAmend(amendId: String, userId: String, command: TstAmendConfirmCommand)

    suspend fun rejectAmend(amendId: String, userId: String, command: TstAmendRejectCommand)

    suspend fun getAmendList(searchParam: TstAmendSearchParam, pageable: Pageable): Page<TstAmendListResponse>

    suspend fun getAmendDetail(amendId: String): TstAmendDetailResponse
}
