package com.idrsys.ailis.actionlog.adapter.web

import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchPage
import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchParam
import com.idrsys.ailis.actionlog.application.required.external.ActionLogSearchPort
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * BO 사용자활동로그 화면의 조회 API.
 *
 * 게이트웨이가 `/api/actionlog/` 접두사를 떼고 `/api/` 로 다시 써서 넘겨주므로
 * 여기서는 `/api` 로 받는다(base-service 등 다른 서비스와 같은 방식).
 */
@RestController
@RequestMapping("/api")
class ActionLogSearchController(
    private val actionLogSearchPort: ActionLogSearchPort,
) {

    @GetMapping("/action-logs")
    suspend fun searchActionLogs(
        param: ActionLogSearchParam,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "15") size: Int,
    ): ActionLogSearchPage {
        return actionLogSearchPort.search(param, normalizePage(page), normalizeSize(size))
    }

    companion object {
        /** ES `from`이 음수면 400을 돌려주므로 여기서 막는다. */
        internal fun normalizePage(page: Int): Int = page.coerceAtLeast(0)

        /**
         * size 상한을 두는 이유는 두 가지다.
         * ES 기본 `index.max_result_window`가 10000이라 그보다 큰 요청은 어차피 실패하고,
         * 상한이 없으면 한 번의 요청으로 인덱스를 통째로 끌어올 수 있다.
         */
        internal fun normalizeSize(size: Int): Int = size.coerceIn(1, MAX_PAGE_SIZE)

        internal const val MAX_PAGE_SIZE = 1000
    }
}
