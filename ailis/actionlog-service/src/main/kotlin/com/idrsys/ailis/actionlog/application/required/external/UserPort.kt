package com.idrsys.ailis.actionlog.application.required.external

import com.idrsys.ailis.actionlog.application.dto.UserSummary

interface UserPort {
    /**
     * 사용자 ID 목록으로 사용자/부서 정보를 한 번에 조회한다.
     * 존재하지 않는 ID는 응답에서 그냥 빠지므로, 호출부가 누락분을 처리해야 한다.
     */
    suspend fun findUsersByIds(userIds: Collection<String>): List<UserSummary>
}
