package com.idrsys.ailis.req.application.required.repository.tstResample

/**
 * 리샘플 재의뢰 존재 조회.
 */
interface ResampleOrderRepository {
    /**
     * 원 의뢰 항목에 대한 재의뢰가 이미 있는가.
     * 판정: 참조항목 TA0093 = [originKey] 인 의뢰가 존재하고, 그 의뢰에 [tstCd] 검사항목이 있으면 true.
     * BO/FO 결과 목록의 resample_ordered_yn 파생과 같은 규칙이다.
     *
     * @param originKey 원 의뢰의 15자리 접수번호 (ResampleOrigin.key)
     */
    suspend fun existsResampleOrder(originKey: String, tstCd: String): Boolean
}
