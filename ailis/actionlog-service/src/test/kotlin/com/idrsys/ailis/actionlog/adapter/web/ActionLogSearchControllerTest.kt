package com.idrsys.ailis.actionlog.adapter.web

import com.idrsys.ailis.actionlog.adapter.web.ActionLogSearchController.Companion.MAX_PAGE_SIZE
import com.idrsys.ailis.actionlog.adapter.web.ActionLogSearchController.Companion.normalizePage
import com.idrsys.ailis.actionlog.adapter.web.ActionLogSearchController.Companion.normalizeSize
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ActionLogSearchControllerTest {

    @Test
    fun `음수 페이지는 첫 페이지로 본다`() {
        // ES from이 음수면 400을 돌려준다.
        assertEquals(0, normalizePage(-1))
        assertEquals(0, normalizePage(0))
        assertEquals(7, normalizePage(7))
    }

    @Test
    fun `size는 1 이상 상한 이하로 맞춘다`() {
        assertEquals(1, normalizeSize(0), "0이면 ES가 결과를 안 주고 totalPages 계산도 무의미해진다")
        assertEquals(1, normalizeSize(-10))
        assertEquals(15, normalizeSize(15))
        assertEquals(MAX_PAGE_SIZE, normalizeSize(MAX_PAGE_SIZE))
    }

    @Test
    fun `상한을 넘는 size는 잘라낸다`() {
        // 상한이 없으면 한 번의 요청으로 인덱스를 통째로 끌어올 수 있고,
        // ES 기본 max_result_window(10000)를 넘으면 어차피 실패한다.
        assertEquals(MAX_PAGE_SIZE, normalizeSize(50_000))
        assertEquals(MAX_PAGE_SIZE, normalizeSize(Int.MAX_VALUE))
    }
}
