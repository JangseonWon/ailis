package com.idrsys.ailis.bogateway.infrastructure.security

import org.springframework.security.authorization.AuthenticatedReactiveAuthorizationManager
import org.springframework.security.authorization.AuthorizationDecision
import org.springframework.security.authorization.ReactiveAuthorizationManager
import org.springframework.security.core.Authentication
import org.springframework.security.web.server.authorization.AuthorizationContext
import org.springframework.stereotype.Component
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

/**
 * 요청 시 조회 방식의 인가 판정기.
 *
 * SecurityWebFilterChain 에는 이 매니저 하나만 anyExchange().access(...) 로 등록되고,
 * 실제 규칙은 요청마다 ResourceAuthorityStore 에서 읽는다(메모리 참조 — DB 조회 아님).
 * 그래서 스토어의 목록만 교체하면 재기동 없이 판정 기준이 바뀐다.
 *
 * 판정 의미는 기존 체인과 동일하게 유지한다:
 * - 등록 순서 first-match (concatMap 이 순차 평가를 보장)
 * - 매칭 규칙의 delegate 판정 (permitAll 또는 hasAnyAuthority 동등)
 * - 어느 규칙에도 매칭되지 않으면 인증만 요구 — 기존 anyExchange().authenticated() 동등
 */
@Component
class DynamicAuthorizationManager(
    private val store: ResourceAuthorityStore,
) : ReactiveAuthorizationManager<AuthorizationContext> {

    override fun check(
        authentication: Mono<Authentication>,
        context: AuthorizationContext,
    ): Mono<AuthorizationDecision> =
        Flux.fromIterable(store.current())
            .concatMap { rule ->
                rule.matcher.matches(context.exchange)
                    .filter { it.isMatch }
                    .map { rule }
            }
            .next()
            .flatMap { rule -> rule.delegate.check(authentication, context) }
            .switchIfEmpty(Mono.defer { UNMATCHED_FALLBACK.check(authentication, context) })

    companion object {
        // 미매칭 요청의 기본 정책. 기존 anyExchange().authenticated() 와 동일한 Spring 매니저.
        private val UNMATCHED_FALLBACK =
            AuthenticatedReactiveAuthorizationManager.authenticated<AuthorizationContext>()
    }
}
