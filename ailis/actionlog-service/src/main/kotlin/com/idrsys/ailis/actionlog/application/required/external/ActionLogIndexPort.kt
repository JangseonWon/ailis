package com.idrsys.ailis.actionlog.application.required.external

import com.idrsys.ailis.actionlog.application.dto.BulkIndexResult
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog

interface ActionLogIndexPort {
    /**
     * 액션로그를 한 번에 색인한다.
     *
     * 색인 요청 자체가 실패하면(인증 오류, 접속 불가 등) 예외를 던지고,
     * 문서별로 갈리는 결과는 BulkIndexResult로 돌려준다.
     */
    suspend fun bulkIndex(actionLogs: List<EnrichedActionLog>): BulkIndexResult
}
