package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.json.JsonMapper
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class SearchResponseTest {

    private val objectMapper: ObjectMapper = JsonMapper.builder()
        .addModule(ParameterNamesModule())
        .build()

    /** ES가 실제로 돌려주는 모양 그대로. 우리가 안 쓰는 필드도 함께 넣어 무시되는지 본다. */
    private val responseJson = """
        {
          "took": 5,
          "timed_out": false,
          "_shards": { "total": 1, "successful": 1, "skipped": 0, "failed": 0 },
          "hits": {
            "total": { "value": 8, "relation": "eq" },
            "max_score": null,
            "hits": [
              {
                "_index": "action-log-dev-000001",
                "_id": "0-5764",
                "_score": null,
                "_source": {
                  "create_dtime": "2026-08-05T10:49:01.018+09:00",
                  "program_path": "/system/UserActivityLog",
                  "api_url": "/api/base/system-codes/by-cates",
                  "api_method": "GET",
                  "req_param": "{cateCds=[DT]}",
                  "access_ip_addr": "10.42.0.0",
                  "creator": "TEST001",
                  "user_nm": "홍길동3",
                  "dept_cd": "80032792",
                  "dept_nm": "IS팀"
                },
                "sort": [1785894541018]
              }
            ]
          }
        }
    """.trimIndent()

    @Test
    fun `ES 응답을 화면이 쓰는 항목으로 바꾼다`() {
        val response = objectMapper.readValue(responseJson, SearchResponse::class.java)
        val items = response.toItems()

        assertEquals(1, items.size)
        val item = items[0]

        // 문서 ID가 화면 DataTable의 dataKey가 된다. RDB 시절 시퀀스 PK를 대신한다.
        assertEquals("0-5764", item.actionLogId)
        assertEquals("/system/UserActivityLog", item.programPath)
        assertEquals("/api/base/system-codes/by-cates", item.apiUrl)
        assertEquals("GET", item.apiMethod)
        assertEquals("{cateCds=[DT]}", item.reqParam)
        assertEquals("10.42.0.0", item.accessIpAddr)
        // ES의 creator가 화면의 사용자아이디다.
        assertEquals("TEST001", item.userId)
        assertEquals("홍길동3", item.userNm)
        assertEquals("80032792", item.deptCd)
        assertEquals("IS팀", item.deptNm)
    }

    @Test
    fun `총건수는 근사치가 아니라 실제 값을 읽는다`() {
        val response = objectMapper.readValue(responseJson, SearchResponse::class.java)
        assertEquals(8L, response.hits.total.value)
    }

    @Test
    fun `색인된 오프셋 시각을 KST 로컬시각으로 되돌린다`() {
        // 화면은 오프셋 없는 문자열을 그대로 잘라 쓰므로, 여기서 KST 기준 로컬시각이 되어야 한다.
        assertEquals(
            LocalDateTime.parse("2026-08-05T10:49:01.018"),
            SearchResponse.parseCreateDtime("2026-08-05T10:49:01.018+09:00"),
        )
    }

    @Test
    fun `다른 오프셋으로 들어온 값도 KST로 환산한다`() {
        // UTC로 색인된 문서가 섞여 있어도 화면에는 KST로 보여야 한다.
        assertEquals(
            LocalDateTime.parse("2026-08-05T10:49:01.018"),
            SearchResponse.parseCreateDtime("2026-08-05T01:49:01.018Z"),
        )
    }

    @Test
    fun `오프셋이 없는 값도 파싱한다`() {
        assertEquals(
            LocalDateTime.parse("2026-08-05T10:49:01.018"),
            SearchResponse.parseCreateDtime("2026-08-05T10:49:01.018"),
        )
    }

    @Test
    fun `시각이 없는 문서는 조용히 넘기지 않고 실패시킨다`() {
        // 매핑이 strict라 정상 경로에서는 생길 수 없다. 생겼다면 드러나야 한다.
        assertThrows(IllegalArgumentException::class.java) {
            SearchResponse.parseCreateDtime(null)
        }
    }

    @Test
    fun `없는 필드는 null로 둔다`() {
        val sparse = """
            {
              "hits": {
                "total": { "value": 1, "relation": "eq" },
                "hits": [
                  {
                    "_id": "0-1",
                    "_source": { "create_dtime": "2026-08-05T10:49:01.018+09:00" }
                  }
                ]
              }
            }
        """.trimIndent()

        val item = objectMapper.readValue(sparse, SearchResponse::class.java).toItems()[0]

        assertEquals("0-1", item.actionLogId)
        // IP를 못 구한 요청은 access_ip_addr 자체가 없다(빈 문자열을 null로 바꿔 색인하므로).
        assertNull(item.accessIpAddr)
        assertNull(item.userNm)
        assertNull(item.deptNm)
    }

    @Test
    fun `결과가 없으면 빈 목록을 돌려준다`() {
        val empty = """
            { "hits": { "total": { "value": 0, "relation": "eq" }, "hits": [] } }
        """.trimIndent()

        val response = objectMapper.readValue(empty, SearchResponse::class.java)
        assertEquals(0, response.toItems().size)
        assertEquals(0L, response.hits.total.value)
    }
}
