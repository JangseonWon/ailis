package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.domain.model.lims.LimsDraftItemInfo
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRequestCommand
import kotlinx.coroutines.flow.Flow

/**
 * LIMS 의뢰 데이터 동기화 배치 UseCase
 *
 * 처리 흐름:
 * 1. req-service에서 LACD_DRAFT 검사항목 조회 (Reader)
 * 2. LIMS API 전송 포맷으로 변환 + cust_nm 조회 (Processor)
 * 3. LIMS API 전송 후 lims_apply_cd 업데이트 (Writer)
 */
interface LimsRequestSyncUseCase {
    /**
     * LIMS 미전송 검사항목 조회 (Reader)
     */
    suspend fun readLimsDraftItems(tstReqDt: String? = null): Flow<LimsDraftItemInfo>

    /**
     * LIMS 전송 포맷으로 변환 (Processor)
     * nullFields가 있으면 Writer에서 LIMS 미전송 후 LACD_FAIL 처리
     */
    suspend fun processLimsDraftItem(item: LimsDraftItemInfo): LimsRequestCommand

    /**
     * LIMS API 전송 후 lims_apply_cd 업데이트 (Writer)
     * - 전송 성공: LACD_SEND
     * - 전송 실패: LACD_FAIL (예외 삼키고 계속 진행)
     */
    suspend fun writeLimsRequests(chunk: List<LimsRequestCommand>)
}
