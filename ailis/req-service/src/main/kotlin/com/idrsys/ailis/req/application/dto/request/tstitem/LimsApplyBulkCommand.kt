package com.idrsys.ailis.req.application.dto.request.tstItem

/**
 * LIMS 적용 코드 벌크 업데이트 커맨드
 *
 * LACD_SEND: 전송 완료
 * LACD_FAIL: 전송 실패
 */
data class LimsApplyBulkCommand(
    val updates: List<LimsApplyItem>
)

data class LimsApplyItem(
    val tstItemId: String,
    val limsApplyCd: String
)
