package com.idrsys.ailis.bogateway.infrastructure.security

import com.idrsys.ailis.bogateway.infrastructure.dto.ResourceAuthority
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpMethod
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.web.server.authorization.AuthorizationContext
import reactor.core.publisher.Mono

/**
 * 기존 체인(pathMatchers().permitAll()/hasAnyAuthority() + anyExchange().authenticated())과
 * 판정 의미가 동일한지 고정하는 테스트. 리팩토링의 회귀 방지가 목적이다.
 */
class DynamicAuthorizationManagerTest {

    private lateinit var store: ResourceAuthorityStore
    private lateinit var manager: DynamicAuthorizationManager

    @BeforeEach
    fun setUp() {
        store = ResourceAuthorityStore()
        manager = DynamicAuthorizationManager(store)
        store.replaceAll(
            listOf(
                // 순서 중요(first-match): 구체 경로가 앞에 온다 — base-service 정렬과 동일한 형태
                ResourceAuthority("/api/pub/**", HttpMethod.GET, 2, setOf("ALL")),
                ResourceAuthority("/api/admin/**", HttpMethod.GET, 2, setOf("AUTH_ADMIN")),
                ResourceAuthority("/api/admin/**", HttpMethod.POST, 2, setOf("AUTH_SUPER")),
            )
        )
    }

    private fun decide(method: HttpMethod, path: String, auth: Authentication?): Boolean {
        val exchange = MockServerWebExchange.from(MockServerHttpRequest.method(method, path).build())
        val authMono = if (auth != null) Mono.just(auth) else Mono.empty()
        return manager.check(authMono, AuthorizationContext(exchange)).block()!!.isGranted
    }

    private fun authWith(vararg authorities: String): Authentication =
        UsernamePasswordAuthenticationToken("tester", "n/a", authorities.map { SimpleGrantedAuthority(it) })

    @Test
    fun `ALL 규칙은 인증 없이 허용된다 - 기존 permitAll 동등`() {
        assertTrue(decide(HttpMethod.GET, "/api/pub/notice", auth = null))
    }

    @Test
    fun `권한 규칙은 해당 권한 보유 시에만 허용된다 - 기존 hasAnyAuthority 동등`() {
        assertTrue(decide(HttpMethod.GET, "/api/admin/users", authWith("AUTH_ADMIN")))
        assertFalse(decide(HttpMethod.GET, "/api/admin/users", authWith("AUTH_OTHER")))
        assertFalse(decide(HttpMethod.GET, "/api/admin/users", auth = null))
    }

    @Test
    fun `같은 경로라도 메서드가 다르면 다른 규칙으로 판정된다`() {
        // GET 은 AUTH_ADMIN, POST 는 AUTH_SUPER
        assertFalse(decide(HttpMethod.POST, "/api/admin/users", authWith("AUTH_ADMIN")))
        assertTrue(decide(HttpMethod.POST, "/api/admin/users", authWith("AUTH_SUPER")))
    }

    @Test
    fun `어느 규칙에도 미매칭이면 인증만 요구한다 - 기존 anyExchange authenticated 동등`() {
        assertTrue(decide(HttpMethod.GET, "/api/unknown", authWith("ANY_AUTH")))
        assertFalse(decide(HttpMethod.GET, "/api/unknown", auth = null))
    }

    @Test
    fun `겹치는 규칙은 등록 순서 first-match 로 판정된다`() {
        store.replaceAll(
            listOf(
                ResourceAuthority("/api/pub/special", HttpMethod.GET, 3, setOf("AUTH_SPECIAL")),
                ResourceAuthority("/api/pub/**", HttpMethod.GET, 2, setOf("ALL")),
            )
        )
        // 앞의 구체 규칙이 이겨야 한다 — 권한 없으면 거부 (ALL 규칙까지 내려가면 안 됨)
        assertFalse(decide(HttpMethod.GET, "/api/pub/special", authWith("AUTH_OTHER")))
        assertTrue(decide(HttpMethod.GET, "/api/pub/other", authWith("AUTH_OTHER")))
    }

    @Test
    fun `스토어 교체만으로 같은 요청의 판정이 재기동 없이 바뀐다 - 이번 개선의 핵심 시나리오`() {
        val auth = authWith("AUTH_NEW")
        assertFalse(decide(HttpMethod.GET, "/api/admin/users", auth))

        // 화면에서 권한 변경 → 이벤트 → refresh → replaceAll 에 해당
        store.replaceAll(listOf(ResourceAuthority("/api/admin/**", HttpMethod.GET, 2, setOf("AUTH_NEW"))))
        assertTrue(decide(HttpMethod.GET, "/api/admin/users", auth))
    }

    @Test
    fun `빈 스토어(기동 로드 전)에서는 인증만 요구하는 기본 정책으로 동작한다`() {
        store.replaceAll(emptyList())
        assertFalse(decide(HttpMethod.GET, "/api/anything", auth = null))
        assertTrue(decide(HttpMethod.GET, "/api/anything", authWith("ANY")))
    }
}
