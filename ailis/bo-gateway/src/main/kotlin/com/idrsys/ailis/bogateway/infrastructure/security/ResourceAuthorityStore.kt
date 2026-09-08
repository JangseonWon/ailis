package com.idrsys.ailis.bogateway.infrastructure.security

import com.idrsys.ailis.bogateway.infrastructure.dto.ResourceAuthority
import org.springframework.security.authorization.AuthorityReactiveAuthorizationManager
import org.springframework.security.authorization.AuthorizationDecision
import org.springframework.security.authorization.ReactiveAuthorizationManager
import org.springframework.security.web.server.authorization.AuthorizationContext
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatcher
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono
import java.util.concurrent.atomic.AtomicReference

/**
 * 컴파일된 권한 규칙 1건.
 *
 * 판정(delegate)은 직접 구현하지 않고 Spring Security 의 매니저를 그대로 위임한다 —
 * 기존 체인의 pathMatchers().permitAll() / hasAnyAuthority() 와 판정 의미가
 * 한 치도 달라지지 않게 하기 위해서다.
 */
class CompiledResourceRule(
    val matcher: ServerWebExchangeMatcher,
    val delegate: ReactiveAuthorizationManager<AuthorizationContext>,
    /** 갱신/디버그 로그용 식별자 (예: "GET /api/resources") */
    val description: String,
)

/**
 * 동적 권한 규칙 저장소.
 *
 * 기존에는 이 규칙들이 SecurityWebFilterChain 에 빌드 시점에 새겨져(불변) 재기동 없이는
 * 갱신할 수 없었다. 이 저장소가 규칙을 참조 교체 가능한 형태로 분리해서,
 * DynamicAuthorizationManager 가 요청마다 최신 목록을 읽게 한다.
 *
 * - 교체는 AtomicReference.set 으로 원자적: 판정 스레드는 언제나 "완전한 옛 목록" 아니면
 *   "완전한 새 목록"만 본다. 반쪽 상태 없음.
 * - 목록 순서는 first-match 판정이므로 보존해야 한다. base-service 가
 *   DEPTH desc, PATH desc, METHOD asc 로 정렬해 내려준다(구체적인 경로가 먼저 매칭되도록).
 * - actuator 등 관제가 의존하는 정적 permitAll 은 여기 넣지 않는다 — 갱신 로직·DB 상태와
 *   무관하게 살아 있어야 하므로 ReactiveSecurityConfig 의 체인에 직접 고정한다.
 */
@Component
class ResourceAuthorityStore {

    private val rules = AtomicReference<List<CompiledResourceRule>>(emptyList())

    /** 조회 성공분만으로 통째 교체한다. 부분 갱신 없음. */
    fun replaceAll(resourceList: List<ResourceAuthority>) {
        rules.set(resourceList.map { compile(it) })
    }

    fun current(): List<CompiledResourceRule> = rules.get()

    fun size(): Int = rules.get().size

    private fun compile(resource: ResourceAuthority): CompiledResourceRule {
        // 기존 체인과 동일한 매칭 시맨틱을 위해 같은 팩토리(pathMatchers → PathPattern)를 쓴다.
        val matcher = if (resource.method != null) {
            ServerWebExchangeMatchers.pathMatchers(resource.method, resource.resourceUrl)
        } else {
            ServerWebExchangeMatchers.pathMatchers(resource.resourceUrl)
        }
        // "ALL" = permitAll. 그 외에는 hasAnyAuthority 와 동일한 Spring 매니저에 위임.
        val delegate = if (resource.authorities.contains("ALL")) {
            PERMIT_ALL
        } else {
            AuthorityReactiveAuthorizationManager.hasAnyAuthority(*resource.authorities.toTypedArray())
        }
        return CompiledResourceRule(
            matcher = matcher,
            delegate = delegate,
            description = "${resource.method ?: "ANY"} ${resource.resourceUrl}",
        )
    }

    companion object {
        private val PERMIT_ALL = ReactiveAuthorizationManager<AuthorizationContext> { _, _ ->
            Mono.just(AuthorizationDecision(true))
        }
    }
}
