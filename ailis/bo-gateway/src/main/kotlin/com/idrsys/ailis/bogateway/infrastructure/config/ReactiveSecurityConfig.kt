package com.idrsys.ailis.bogateway.infrastructure.config

import com.idrsys.ailis.bogateway.infrastructure.dto.AuthenticationAdmin
import com.idrsys.ailis.bogateway.infrastructure.dto.LoginAdmin
import com.idrsys.ailis.bogateway.infrastructure.security.DynamicAuthorizationManager
import com.idrsys.ailis.bogateway.infrastructure.service.RefreshTokenManageService
import com.idrsys.ailis.bogateway.infrastructure.service.ResourceAuthorityRefreshService
import com.idrsys.web.jwt.JwtProvider
import com.idrsys.web.jwt.JwtProvider.Tokens
import com.idrsys.web.jwt.JwtTokenProvider
import io.github.oshai.kotlinlogging.KotlinLogging
import io.jsonwebtoken.Jwts
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import kotlinx.coroutines.runBlocking
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseCookie
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.http.server.reactive.ServerHttpResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.SecurityWebFiltersOrder
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.ReactiveSecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.security.web.server.SecurityWebFilterChain
import org.springframework.security.web.server.authentication.AuthenticationWebFilter
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository
import org.springframework.stereotype.Component
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono

@EnableWebFluxSecurity
@Configuration
class ReactiveSecurityConfig {
    private val log = KotlinLogging.logger {}

    @Value("\${frontend.domain:}")
    private val frontendDomainList: List<String> = emptyList()

    @Value("\${jwt.secretkey: jhdsakhfjdhfhskahfjhdsahfhkhkdjhdkshfkhksdshdfkhsa}")
    private val jwtSecretKey: String =""

    @Value("\${jwt.access-token.timeout}")
    private val accessTokenTimeout: Long = 60L * 5L

    @Value("\${jwt.refresh-token.timeout}")
    private val refreshTokenTimeout: Long = 60L * 30L

    @Bean
    fun jwtProvider(): JwtProvider {
        log.debug { "accessTokenTimeout=$accessTokenTimeout, refreshTokenTimeout=$refreshTokenTimeout" }
        return JwtTokenProvider(jwtSecretKey, accessTokenTimeout, refreshTokenTimeout)
    }

    /**
     * 기동 시 권한 규칙 최초 로드.
     * ApplicationRunner 는 readiness 가 올라가기 전에 완료되므로 "규칙 없는 상태로
     * 트래픽 수신" 창이 없다. 실패 시 예외를 던져 기동을 중단시킨다 — 권한정보 없는
     * 게이트웨이가 배포되지 않게 하는 기존 fail-fast(ctx.close) 와 같은 의도.
     * (기동 후의 갱신 실패는 여기와 달리 기존 규칙 유지 — ResourceAuthorityRefreshService 참고)
     */
    @Bean
    fun authzRulesInitializer(refreshService: ResourceAuthorityRefreshService) = ApplicationRunner {
        runBlocking {
            try {
                refreshService.initialLoad()
            } catch (e: Exception) {
                log.error(e) { "권한정보 조회 실패. BO API GW 종료!!!" }
                throw IllegalStateException("권한정보 조회 실패. BO API GW 종료!!!", e)
            }
        }
    }

    @Bean
    fun jwtSecurityWebFilterChain(
        http: ServerHttpSecurity,
        usernameAuthenticationFilter: AuthenticationWebFilter,
        jwtCookieProvider: JwtCookieProvider,
        refreshTokenManageService: RefreshTokenManageService,
        dynamicAuthorizationManager: DynamicAuthorizationManager
        ): SecurityWebFilterChain {
        return http
            .formLogin { formLoginSpce: ServerHttpSecurity.FormLoginSpec -> formLoginSpce.disable() }
            .csrf {
                it.disable()
            }
            .httpBasic {
                it.disable()
            }
            .cors {
                it.configurationSource { _ ->
                    val config = CorsConfiguration()
                    config.allowCredentials = true
                    frontendDomainList.forEach { config.addAllowedOrigin(it) }
                    config.addAllowedMethod(HttpMethod.GET)
                    config.addAllowedMethod(HttpMethod.POST)
                    config.addAllowedMethod(HttpMethod.PUT)
                    config.addAllowedMethod(HttpMethod.PATCH)
                    config.addAllowedMethod(HttpMethod.DELETE)
                    config.addAllowedMethod(HttpMethod.HEAD)
                    config.addAllowedHeader("*")
                    config.maxAge = 3600
                    config
                }
            }
            .exceptionHandling {
                it.authenticationEntryPoint { exchange, _ ->
                    Mono.fromRunnable {
                        exchange.response.statusCode = HttpStatus.UNAUTHORIZED
                    }
                }
                    .accessDeniedHandler { exchange, _ ->
                        Mono.fromRunnable {
                            exchange.response.statusCode = HttpStatus.FORBIDDEN
                        }
                    }
            }
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())       // stateless 방식
            .authorizeExchange { authorizeExchange ->
                // ── 정적 permitAll (관제 의존 — 동적 규칙에 절대 넣지 말 것) ──────────────
                // 아래 5개는 DB·Kafka·갱신 로직이 어떤 상태여도 살아 있어야 하므로
                // ResourceAuthorityStore 가 아니라 체인에 직접 고정한다.
                //
                // /actuator/prometheus 는 Prometheus 스크랩 대상. 이게 없으면 미매칭 →
                // 인증 요구에 걸려 401 이 되고, 게이트웨이 지표가 전혀 수집되지 않는다
                // (2026-08-13 ~ 미해결이었음).
                //
                // ⚠️ 외부 노출 주의. 인그레스가 path: / Prefix 로 모든 경로를 이 게이트웨이로
                //    보내므로, permitAll 만 하면 사내망에서 https://<host>/actuator/prometheus
                //    가 열린다. 그래서 ailis-deploy/actuator-deny-ingress.yaml 로 외부 경로를
                //    막는다. 두 곳이 짝이다 — 한쪽만 있으면 안 된다.
                //
                // 노출 내용은 API 엔드포인트 목록·요청량·에러율·JVM 이다. 자격증명은 없다.
                // management.endpoints.web.exposure.include 가 health,info,prometheus 뿐이라
                // env / heapdump / configprops 는 애초에 열리지 않는다(ailis-app-config).
                authorizeExchange.pathMatchers(HttpMethod.GET, "/actuator/health/readiness").permitAll()
                authorizeExchange.pathMatchers(HttpMethod.GET, "/actuator/health/liveness").permitAll()
                authorizeExchange.pathMatchers(HttpMethod.GET, "/actuator/prometheus").permitAll()
                authorizeExchange.pathMatchers(HttpMethod.GET, "/static/**").permitAll()
                authorizeExchange.pathMatchers(HttpMethod.GET, "/robots.txt").permitAll()

                // ── 동적 규칙 (base_scm.csy_resource) ───────────────────────────────────
                // 규칙은 체인에 새기지 않는다. 요청마다 ResourceAuthorityStore 의 최신 목록으로
                // 판정하는 매니저에 위임 — 스토어 교체만으로 재기동 없이 반영된다.
                // 미매칭 요청은 매니저 내부에서 기존 anyExchange().authenticated() 와
                // 동일하게 인증만 요구한다.
                authorizeExchange.anyExchange().access(dynamicAuthorizationManager)
            }
            .addFilterAt(JwtCookieAuthenticationFilter(jwtCookieProvider, refreshTokenManageService), SecurityWebFiltersOrder.HTTP_BASIC)
            .addFilterAt(usernameAuthenticationFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            .build()
    }
}

class JwtCookieAuthenticationFilter(val jwtProvider: JwtCookieProvider, val refreshTokenManageService: RefreshTokenManageService) : WebFilter {
    private val log = KotlinLogging.logger {}

    /** @@@ 기존로직과 달라진 부분!! */
    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> = mono {
        val path = exchange.request.path.value()

        // 로그인 URL은 usernameAuthenticationFilter가 처리하므로 JWT filter skip
        if (path == "/api/auth/adminLogin") {
            return@mono chain.filter(exchange).awaitFirstOrNull()
        }

        val tokens = resolveTokens(exchange.request)

        // 알수없는 간헐적으로 발생하는 JsonParsing 오류 발생으로 인해 추가 (로그인시 간헐적 발생.. 원인을 못찾는 중)
        if (tokens.accessToken.isEmpty() && tokens.refreshToken.isEmpty()) {
            log.debug { "Token is empty. Proceeding without authentication." }
            return@mono chain.filter(exchange).awaitFirstOrNull()
        }

        if (jwtProvider.validateToken(tokens.accessToken)) {
            // fo-gateway와 동일한 원인의 버그 수정: 기존엔 chain.filter(다운스트림 프록시 호출)까지 try 블록 안에 있어서,
            // JWT 파싱과 무관한 다운스트림 에러(예: 응답 처리 중 예외)까지 "invalid token"으로 오인해 정상 쿠키를 지워버렸다.
            // try는 getAuthentication()의 JWT 파싱 실패만 잡도록 범위를 좁힌다.
            val authentication = try {
                jwtProvider.getAuthentication(tokens.accessToken)
            } catch (e: Exception) {
                log.warn { "Invalid access token, clearing cookies: ${e.message}" }
                jwtProvider.clearAuthCookies(exchange.response)
                return@mono chain.filter(exchange).awaitFirstOrNull()
            }
            // authentication 전체를 찍으면 Details(LoginAdmin)와 principal(User) 양쪽에서 email과
            // 권한 목록이 중복 출력되어 요청 1건당 약 1,500자가 쌓인다. 식별에 필요한 adminId만 남긴다.
            // (토큰 원문은 AbstractAuthenticationToken.toString()이 Credentials=[PROTECTED]로 가려준다)
            log.info { "Access Token is valid. adminId=${authentication.name}" }
            return@mono chain.filter(exchange)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication)).awaitFirstOrNull()
        }
        // accessToken 만료 && refreshToken 유효 => 토큰 재발급
        else if (jwtProvider.validateToken(tokens.refreshToken)) {
            // 토큰 원문은 남기지 않는다. 이 분기는 accessToken 만료 + refreshToken 유효가 이미 확정된
            // 지점이므로, 재발급 흐름 추적에는 요청 경로와 기존 accessToken 쿠키 유무만으로 충분하다.
            log.debug { ">>>>>>> Refresh token: path - ${exchange.request.path}, expired access token present - ${tokens.accessToken.isNotEmpty()}" }
            val authentication = try {
                jwtProvider.getAuthentication(tokens.refreshToken)
            } catch (e: Exception) {
                log.warn { "Invalid refresh token, clearing cookies: ${e.message}" }
                jwtProvider.clearAuthCookies(exchange.response)
                return@mono chain.filter(exchange).awaitFirstOrNull()
            }

            // tokenRefresh 엔드포인트는 Handler에서 직접 재발급하므로 filter에서는 인증 컨텍스트만 설정하고 재발급 skip
            if (path == "/api/auth/token/refresh") {
                return@mono chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication)).awaitFirstOrNull()
            }

            val nwTokens = try {
                refreshTokenManageService.refreshAuthToken((authentication.details as LoginAdmin).authAdmin.adminId, tokens.refreshToken) {
                    jwtProvider.createToken {
                        // LoginAdmin 전체에는 email·권한 목록이 들어 있으므로 adminId만 남긴다.
                        // 로그가 authUser를 참조하도록 캐스팅을 로그 앞으로 옮겼다(부작용 없음).
                        val authUser = (authentication.details as LoginAdmin).authAdmin
                        log.debug { "Creating token for member: adminId=${authUser.adminId}" }
                        Jwts.claims().setSubject(authUser.adminId).apply {
                            this["adminId"] = authUser.adminId.toString()
                            this["email"] = authUser.email
                            this["userStat"] = authUser.userStat
                            this["roleCodes"] = authUser.roleCodes.joinToString(",")
                            this["authorities"] = authUser.authorities.joinToString(",")
                        }
                    }
                }
            } catch (e: Exception) {
                log.warn { "Failed to refresh token (Redis key may have expired), clearing cookies: ${e.message}" }
                jwtProvider.clearAuthCookies(exchange.response)
                return@mono chain.filter(exchange).awaitFirstOrNull()
            }

            jwtProvider.refreshAuthCookies(nwTokens, exchange.response)
            val noneAuthCookies = exchange.request.cookies.toList().filter { (key, _) -> key != JwtProvider.accessTokenKey && key != JwtProvider.refreshTokenKey }
            val cookieStr = "${JwtProvider.accessTokenKey}=${nwTokens.accessToken}; ${JwtProvider.refreshTokenKey}=${nwTokens.refreshToken}".let {
                it + noneAuthCookies.joinToString("; ", "; ", "; ") { (key, values) -> "${key}=${values.first().value}" }
            }
            val mutateRequest = exchange.request.mutate().header("Cookie", cookieStr).build()

            return@mono chain.filter(exchange.mutate().request(mutateRequest).build())
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication)).awaitFirstOrNull()
        }
        jwtProvider.clearAuthCookies(exchange.response)
        return@mono chain.filter(exchange).awaitFirstOrNull()
    }

    /** @@@ 기존로직과 달라진 부분!! */
    private fun resolveTokens(request: ServerHttpRequest): Tokens {
        val accessToken = request.cookies[JwtProvider.accessTokenKey]?.firstOrNull()?.value ?: ""
        val refreshToken = request.cookies[JwtProvider.refreshTokenKey]?.firstOrNull()?.value ?: ""
        // 토큰 원문은 남기지 않는다. 쿠키 파싱 결과 확인이 목적이므로 존재 여부만 찍는다.
        log.debug { "Resolved Tokens - access present: ${accessToken.isNotEmpty()}, refresh present: ${refreshToken.isNotEmpty()}" }

        return Tokens(accessToken, refreshToken)
    }
}

@Component
class JwtCookieProvider(private val jwtProvider: JwtProvider, private val refreshTokenManageService: RefreshTokenManageService) : JwtProvider by jwtProvider {
    private val log = KotlinLogging.logger {}

    fun getAuthentication(token: String): Authentication {
        val claims = jwtProvider.getClaim(token)
        val authUser = AuthenticationAdmin().jwtAuthenticationUserByJwtClaims(claims)
        val principal = User(authUser.adminId, "", authUser.authorities.map { SimpleGrantedAuthority(it) })
        val userToken = UsernamePasswordAuthenticationToken(
            principal,
            token,
            principal.authorities
        )
        userToken.details = LoginAdmin(authUser)

        return userToken
    }

    fun makeSecureCookie(cookieName: String, cookieValue: String, expiredSec: Long, domain: String?): ResponseCookie {
        val cookie = ResponseCookie.from(cookieName, cookieValue)
            .maxAge(expiredSec)
            .path("/")
            .httpOnly(true)
            // 클라이언트와 서버의 origin이 상이한 경우 sameSite("None") 으로 설정해야 정상적으로 사용가능. sameSite("None")으로 설정 안할 경우 쿠키를 response header 로 담아서 return 해봤자 브라우저단에서 무시.
            .sameSite("None")
            // sameSite("None")일 경우 secure=true 로만 사용 가능 (secure=true 는 https 환경에서만 사용 가능한 쿠키 라는 의미 , 단 localhost는 예외적으로 http 에서 사용 가능)
            .secure(true)

        return domain?.let {
            cookie.domain(it)
        }?.build() ?: cookie.build()
    }

    /** @@@ 기존로직에서 추가된 부분!! */
    suspend fun setAuthCookies(tokens: Tokens, response: ServerHttpResponse, cookieDomain: String? = null) {
        val subDomain = cookieDomain?.run {
            this.split(".").let {
                if (it.size > 1) "." + it.subList(1, it.size).joinToString(".") else it[0]
            }
        }
        log.debug { ">>>>>>> cookie domain: ${cookieDomain}, sub domain: ${subDomain}" }

        response.addCookie(
            makeSecureCookie(JwtProvider.accessTokenKey, tokens.accessToken, accessTokenValidTime, subDomain)
        )

        response.addCookie(
            makeSecureCookie(JwtProvider.refreshTokenKey, tokens.refreshToken, refreshTokenValidTime, subDomain)
        )

        refreshTokenManageService.saveNewToken(tokens, jwtProvider.refreshTokenValidTime)
    }

    suspend fun refreshAuthCookies(
        tokens: Tokens,
        response: ServerHttpResponse,
        cookieDomain: String? = null
    ): Tokens {
        // 새로 갱신된 accessToken은 setAuthCookies에 의해 response에만 설정되기 때문에, api service로 요청이 전달되면 request header에는 만료된 access-token이라서 token 유효성이 실패함.
        // 새로 갱신된 token을 reissue-token으로 request header에 추가하고 api-service에서는 reissue-token header가 있으면 그걸 사용하고 없으면 access-token을 사용하는 방식으로 진행.
        // 새로 갱신된 accessToken로 request cookie도 갱신해주는 방식으로 변경. reissue-tokne 제거.
        this.setAuthCookies(tokens, response, cookieDomain)
        return tokens
    }

    /** @@@ 기존로직에서 추가된 부분!! */
    fun clearAuthCookies(response: ServerHttpResponse) {
        val atk = ResponseCookie.from(JwtProvider.accessTokenKey, "")
            .path("/")
            .maxAge(0)
            .build()
        val rtk = ResponseCookie.from(JwtProvider.refreshTokenKey, "")
            .path("/")
            .maxAge(0)
            .build()
        response.cookies.add(JwtProvider.accessTokenKey, atk)
        response.cookies.add(JwtProvider.refreshTokenKey, rtk)
    }
}
