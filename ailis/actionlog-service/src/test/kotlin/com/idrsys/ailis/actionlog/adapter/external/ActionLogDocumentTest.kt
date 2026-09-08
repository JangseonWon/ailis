package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import org.junit.jupiter.api.Test
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
import java.time.LocalDateTime
import java.time.OffsetDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * ES에 실제로 나가는 JSON 형태를 고정한다.
 *
 * 필드명은 팀에 전달한 인덱스 매핑과 한 글자라도 다르면 안 되는데, 어긋나도 컴파일로는 안 잡히고
 * 색인은 성공한 뒤 조회에서만 비어 보인다. 그래서 직렬화 결과를 직접 확인한다.
 */
class ActionLogDocumentTest {

    private val objectMapper: ObjectMapper = Jackson2ObjectMapperBuilder.json().build()

    private fun enriched(
        accessIpAddr: String? = "10.0.0.1",
        reqParam: String? = "{page=[0]}",
        deptCd: String? = "D001",
        deptNm: String? = "개발팀",
    ) = EnrichedActionLog(
        partition = 2,
        offset = 15000,
        event = ActionLogEvent(
            pageUrl = "/bo/orders",
            requestUrl = "/api/base/orders",
            apiMethod = "GET",
            reqParam = reqParam,
            accessIpAddr = accessIpAddr,
            timestamp = LocalDateTime.parse("2026-07-31T10:15:30.123456"),
            reqUser = "admin01",
        ),
        userNm = "홍길동",
        deptCd = deptCd,
        deptNm = deptNm,
    )

    @Test
    fun `RDB 컬럼명과 같은 snake_case 필드로 직렬화된다`() {
        val json = objectMapper.readTree(objectMapper.writeValueAsString(ActionLogDocument.from(enriched())))

        assertEquals("/bo/orders", json["program_path"].asText())
        assertEquals("/api/base/orders", json["api_url"].asText())
        assertEquals("GET", json["api_method"].asText())
        assertEquals("{page=[0]}", json["req_param"].asText())
        assertEquals("10.0.0.1", json["access_ip_addr"].asText())
        assertEquals("admin01", json["creator"].asText())
        assertEquals("홍길동", json["user_nm"].asText())
        assertEquals("D001", json["dept_cd"].asText())
        assertEquals("개발팀", json["dept_nm"].asText())
    }

    @Test
    fun `create_dtime은 문자열로 나가고 KST 기준 시각을 가리킨다`() {
        val createDtime = objectMapper.readTree(objectMapper.writeValueAsString(ActionLogDocument.from(enriched())))
            .get("create_dtime")

        // 숫자로 나가면 ES가 epoch 밀리초로 읽어 1970년으로 색인된다.
        assertTrue(createDtime.isTextual, "create_dtime은 문자열이어야 한다. 실제: $createDtime")

        // +09:00으로 쓸지 Z로 환산해 쓸지는 매퍼 타임존 설정에 따라 달라지므로, 표기가 아니라 시점으로 비교한다.
        // 이벤트의 timestamp를 KST로 해석하지 않으면 여기서 9시간 어긋난다.
        assertEquals(
            OffsetDateTime.parse("2026-07-31T10:15:30.123456+09:00").toInstant(),
            OffsetDateTime.parse(createDtime.asText()).toInstant(),
        )
    }

    @Test
    fun `IP를 못 구해 빈 문자열로 온 경우 필드를 아예 빼고 보낸다`() {
        // bo-gateway는 remoteAddress가 없으면 빈 문자열을 싣는데, ES의 ip 타입은 빈 문자열을 거부한다.
        val document = ActionLogDocument.from(enriched(accessIpAddr = ""))
        assertNull(document.accessIpAddr)

        val json = objectMapper.readTree(objectMapper.writeValueAsString(document))
        assertFalse(json.has("access_ip_addr"))
    }

    @Test
    fun `null 필드는 문서에 포함하지 않는다`() {
        val document = ActionLogDocument.from(enriched(reqParam = null, deptCd = null, deptNm = null))
        val json = objectMapper.readTree(objectMapper.writeValueAsString(document))

        assertFalse(json.has("req_param"))
        assertFalse(json.has("dept_cd"))
        assertFalse(json.has("dept_nm"))
        // trace_id는 OTel Phase 2 전까지 항상 null이라 역시 빠진다.
        assertFalse(json.has("trace_id"))
        // 빠지면 안 되는 것들은 남아있어야 한다.
        assertTrue(json.has("creator"))
        assertTrue(json.has("create_dtime"))
    }

    @Test
    fun `문서 ID는 partition과 offset으로 만든다`() {
        assertEquals("2-15000", enriched().documentId)
    }
}
