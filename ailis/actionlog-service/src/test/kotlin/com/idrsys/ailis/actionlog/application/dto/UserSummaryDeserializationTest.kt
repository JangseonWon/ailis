package com.idrsys.ailis.actionlog.application.dto

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * base-service `GET /api/inner/users/byids` 응답이 UserSummary로 잘 좁혀지는지 고정한다.
 *
 * 원본 UserResponse는 필드가 20개가 넘고 base-service 사정으로 계속 늘어날 수 있는데 우리는 4개만 쓴다.
 * 모르는 필드가 들어와도 깨지지 않는다는 점과, 중첩된 dept가 제대로 풀리는지를 확인한다.
 */
class UserSummaryDeserializationTest {

    private val objectMapper: ObjectMapper = Jackson2ObjectMapperBuilder.json().build()

    // 실제 UserResponse가 내려주는 형태(우리가 안 쓰는 필드도 일부 포함).
    private val responseJson = """
        [
          {
            "userId": "admin01",
            "userNm": "홍길동",
            "deptCd": "D001",
            "dept": { "deptCd": "D001", "deptNm": "개발팀", "deptLvl": 2, "sortOrder": 1 },
            "empNo": "20260101",
            "emplDivCd": "정규직",
            "userStat": "ACTIVE",
            "ecnyDt": "2026-01-01",
            "basicRoleCd": "ROLE_ADMIN",
            "loginPossYn": true,
            "useYn": true
          },
          {
            "userId": "admin02",
            "userNm": "김철수",
            "deptCd": null,
            "dept": null,
            "empNo": null,
            "emplDivCd": "계약직",
            "userStat": "ACTIVE",
            "ecnyDt": "2026-02-01",
            "basicRoleCd": "ROLE_USER",
            "loginPossYn": true,
            "useYn": true
          }
        ]
    """.trimIndent()

    private fun readUsers(): List<UserSummary> {
        val listType = objectMapper.typeFactory.constructCollectionType(List::class.java, UserSummary::class.java)
        return objectMapper.readValue(responseJson, listType)
    }

    @Test
    fun `필요한 필드만 추려서 역직렬화하고 모르는 필드는 무시한다`() {
        val user = readUsers()[0]

        assertEquals("admin01", user.userId)
        assertEquals("홍길동", user.userNm)
        assertEquals("D001", user.deptCd)
        assertEquals("개발팀", user.dept?.deptNm)
    }

    @Test
    fun `부서가 없는 사용자도 역직렬화한다`() {
        val user = readUsers()[1]

        assertEquals("admin02", user.userId)
        assertEquals("김철수", user.userNm)
        assertNull(user.deptCd)
        assertNull(user.dept)
    }
}
