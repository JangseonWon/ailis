package com.idrsys.ailis.actionlog.adapter.external

import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchParam
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

class ActionLogSearchQueryTest {

    @Suppress("UNCHECKED_CAST")
    private fun filtersOf(query: Map<String, Any>): List<Map<String, Any>> {
        val bool = (query["query"] as Map<String, Any>)["bool"] as Map<String, Any>
        return bool["filter"] as List<Map<String, Any>>
    }

    @Test
    fun `조건이 없으면 match_all로 전체를 조회한다`() {
        val query = ActionLogSearchQuery.build(ActionLogSearchParam(), page = 0, size = 15)

        @Suppress("UNCHECKED_CAST")
        val q = query["query"] as Map<String, Any>
        assertTrue(q.containsKey("match_all"), "조건이 없으면 match_all이어야 한다: $q")
        assertFalse(q.containsKey("bool"), "빈 bool.filter를 만들면 안 된다")
    }

    @Test
    fun `빈 문자열은 조건으로 취급하지 않는다`() {
        val query = ActionLogSearchQuery.build(
            ActionLogSearchParam(userNm = "   ", programPath = ""),
            page = 0,
            size = 15,
        )

        @Suppress("UNCHECKED_CAST")
        val q = query["query"] as Map<String, Any>
        assertTrue(q.containsKey("match_all"), "공백만 있는 값은 무시되어야 한다: $q")
    }

    @Test
    fun `사용자명은 keyword 서브필드에 대소문자 무시 wildcard로 건다`() {
        val query = ActionLogSearchQuery.build(ActionLogSearchParam(userNm = "홍길"), page = 0, size = 15)

        val filters = filtersOf(query)
        assertEquals(1, filters.size, "조건 1개만 있어야 한다: $filters")

        @Suppress("UNCHECKED_CAST")
        val wildcard = filters[0]["wildcard"] as Map<String, Any>

        @Suppress("UNCHECKED_CAST")
        val spec = wildcard["user_nm.keyword"] as Map<String, Any>

        // text 필드에 걸면 한글이 쪼개져 부분일치가 안 된다. keyword 서브필드여야 한다.
        assertEquals("*홍길*", spec["value"])
        assertEquals(true, spec["case_insensitive"])
    }

    @Test
    fun `화면 경로도 keyword 서브필드로 부분일치한다`() {
        val query = ActionLogSearchQuery.build(ActionLogSearchParam(programPath = "system"), page = 0, size = 15)

        @Suppress("UNCHECKED_CAST")
        val wildcard = filtersOf(query)[0]["wildcard"] as Map<String, Any>
        assertTrue(wildcard.containsKey("program_path.keyword"), "실제 필드: ${wildcard.keys}")
    }

    @Test
    fun `사용자가 입력한 와일드카드 문자는 글자 그대로 검색한다`() {
        // 이스케이프하지 않으면 "*"만 입력했을 때 인덱스 전체를 훑는 질의가 된다.
        assertEquals("\\*", ActionLogSearchQuery.escape("*"))
        assertEquals("a\\?b", ActionLogSearchQuery.escape("a?b"))
        assertEquals("\\\\", ActionLogSearchQuery.escape("\\"))
        assertEquals("홍길동", ActionLogSearchQuery.escape("홍길동"))
    }

    @Test
    fun `종료일은 그날 마지막 순간까지 포함하고 KST 오프셋을 붙인다`() {
        val query = ActionLogSearchQuery.build(
            ActionLogSearchParam(
                startDate = LocalDate.parse("2026-08-01"),
                endDate = LocalDate.parse("2026-08-05"),
            ),
            page = 0,
            size = 15,
        )

        @Suppress("UNCHECKED_CAST")
        val range = filtersOf(query)[0]["range"] as Map<String, Any>

        @Suppress("UNCHECKED_CAST")
        val bounds = range["create_dtime"] as Map<String, Any>

        // 오프셋이 없으면 ES가 UTC로 읽어 9시간이 어긋난다.
        assertEquals("2026-08-01T00:00+09:00", bounds["gte"])
        // 종료일 당일 23:59:59.999999999까지 포함해야 그날 로그가 빠지지 않는다.
        assertEquals("2026-08-05T23:59:59.999999999+09:00", bounds["lte"])
    }

    @Test
    fun `시작일만 주면 종료 조건 없이 범위를 만든다`() {
        val query = ActionLogSearchQuery.build(
            ActionLogSearchParam(startDate = LocalDate.parse("2026-08-01")),
            page = 0,
            size = 15,
        )

        @Suppress("UNCHECKED_CAST")
        val bounds = (filtersOf(query)[0]["range"] as Map<String, Any>)["create_dtime"] as Map<String, Any>
        assertTrue(bounds.containsKey("gte"))
        assertFalse(bounds.containsKey("lte"), "종료일을 안 줬으면 상한이 없어야 한다")
    }

    @Test
    fun `조건이 여러 개면 모두 filter에 담긴다`() {
        val query = ActionLogSearchQuery.build(
            ActionLogSearchParam(
                userNm = "홍길",
                programPath = "system",
                startDate = LocalDate.parse("2026-08-01"),
            ),
            page = 0,
            size = 15,
        )

        assertEquals(3, filtersOf(query).size, "AND 조건 3개가 모두 있어야 한다")
    }

    @Test
    fun `페이지 번호는 from으로 환산된다`() {
        assertEquals(0L, ActionLogSearchQuery.build(ActionLogSearchParam(), page = 0, size = 15)["from"])
        assertEquals(45L, ActionLogSearchQuery.build(ActionLogSearchParam(), page = 3, size = 15)["from"])
        assertEquals(15, ActionLogSearchQuery.build(ActionLogSearchParam(), page = 3, size = 15)["size"])
    }

    @Test
    fun `총건수를 근사치로 자르지 않는다`() {
        // 기본값이면 10000에서 잘려 페이지네이션 총건수가 틀어진다.
        assertEquals(true, ActionLogSearchQuery.build(ActionLogSearchParam(), page = 0, size = 15)["track_total_hits"])
    }

    @Test
    fun `최신순 정렬에 보조 정렬을 둬서 페이지 경계가 흔들리지 않게 한다`() {
        @Suppress("UNCHECKED_CAST")
        val sort = ActionLogSearchQuery.build(ActionLogSearchParam(), page = 0, size = 15)["sort"]
            as List<Map<String, Any>>

        assertEquals(2, sort.size, "동일 시각 문서의 순서를 고정할 보조 정렬이 필요하다")

        @Suppress("UNCHECKED_CAST")
        val primary = sort[0]["create_dtime"] as Map<String, Any>
        assertEquals("desc", primary["order"])
        assertTrue(sort[1].containsKey("_doc"), "보조 정렬은 _doc여야 한다: ${sort[1]}")
    }
}
