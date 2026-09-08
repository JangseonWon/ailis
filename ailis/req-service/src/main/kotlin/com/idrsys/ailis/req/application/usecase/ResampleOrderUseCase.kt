package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstResample.ResampleOrderCommand
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse

/**
 * 리샘플 재의뢰 생성 (BO [리샘플 의뢰] 팝업)
 */
interface ResampleOrderUseCase {
    /**
     * 원 의뢰를 복사한 새 의뢰를 자동 채번으로 등록한다. TA0093(1차접수번호)은 서버가 강제 주입한다.
     * @throws IllegalArgumentException 원 의뢰/항목 없음, 리샘플 요청 없음, 이미 재의뢰됨 (→ 400)
     */
    suspend fun createResampleOrder(command: ResampleOrderCommand, creator: String): TstRequestSaveResponse
}
