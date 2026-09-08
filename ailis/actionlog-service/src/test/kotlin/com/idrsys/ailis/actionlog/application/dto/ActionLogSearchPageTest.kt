package com.idrsys.ailis.actionlog.application.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

/**
 * 화면 페이지네이션이 이 값들로 동작하므로, 틀려도 에러가 아니라
 * "다음 페이지 버튼이 안 눌린다" 같은 조용한 오작동으로 나타난다.
 */
class ActionLogSearchPageTest {

    private fun item(id: String) = ActionLogSearchItem(
        actionLogId = id,
        createDtime = LocalDateTime.parse("2026-08-05T10:00:00"),
        programPath = "/system/UserActivityLog",
        apiUrl = "/api/base/users",
        apiMethod = "GET",
        reqParam = null,
        accessIpAddr = null,
        userId = "TEST001",
        userNm = "홍길동",
        deptCd = null,
        deptNm = null,
    )

    private fun items(count: Int) = (1..count).map { item("0-$it") }

    @Test
    fun `총 페이지 수는 나머지가 있으면 올림한다`() {
        assertEquals(3, ActionLogSearchPage.of(items(15), page = 0, size = 15, totalElements = 31).totalPages)
        assertEquals(2, ActionLogSearchPage.of(items(15), page = 0, size = 15, totalElements = 30).totalPages)
        assertEquals(1, ActionLogSearchPage.of(items(1), page = 0, size = 15, totalElements = 1).totalPages)
    }

    @Test
    fun `첫 페이지와 마지막 페이지를 표시한다`() {
        val first = ActionLogSearchPage.of(items(15), page = 0, size = 15, totalElements = 31)
        assertTrue(first.first)
        assertFalse(first.last)

        val middle = ActionLogSearchPage.of(items(15), page = 1, size = 15, totalElements = 31)
        assertFalse(middle.first)
        assertFalse(middle.last)

        val last = ActionLogSearchPage.of(items(1), page = 2, size = 15, totalElements = 31)
        assertFalse(last.first)
        assertTrue(last.last, "마지막 페이지인데 다음 페이지가 있는 것처럼 보이면 안 된다")
    }

    @Test
    fun `결과가 없으면 첫 페이지가 곧 마지막 페이지다`() {
        val page = ActionLogSearchPage.of(emptyList(), page = 0, size = 15, totalElements = 0)

        assertEquals(0, page.totalPages)
        assertEquals(0, page.numberOfElements)
        assertTrue(page.empty)
        assertTrue(page.first)
        // totalPages가 0이라 page >= -1 이 되어 last가 true여야 한다.
        assertTrue(page.last, "결과가 없는데 다음 페이지가 있는 것처럼 보이면 안 된다")
    }

    @Test
    fun `현재 페이지의 건수는 실제 담긴 항목 수다`() {
        val page = ActionLogSearchPage.of(items(1), page = 2, size = 15, totalElements = 31)

        assertEquals(1, page.numberOfElements, "마지막 페이지는 size보다 적을 수 있다")
        assertEquals(15, page.size, "size는 요청한 페이지 크기 그대로다")
        assertEquals(2, page.number)
        assertEquals(31L, page.totalElements)
    }

    @Test
    fun `size가 0이어도 나눗셈으로 터지지 않는다`() {
        val page = ActionLogSearchPage.of(emptyList(), page = 0, size = 0, totalElements = 10)
        assertEquals(0, page.totalPages)
    }
}
