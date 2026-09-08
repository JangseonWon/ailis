package com.idrsys.ailis.fogateway.infrastructure.config

import com.idrsys.ailis.fogateway.infrastructure.dto.AuthenticationUser
import com.idrsys.ailis.fogateway.infrastructure.dto.LoginUserDetails
import com.idrsys.ailis.fogateway.infrastructure.service.RefreshTokenManageService
import com.idrsys.web.jwt.JwtProvider
import com.idrsys.web.jwt.JwtProvider.Tokens
import com.idrsys.web.jwt.JwtTokenProvider
import io.github.oshai.kotlinlogging.KotlinLogging
import io.jsonwebtoken.Jwts
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ConfigurableApplicationContext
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
class ReactiveSecurityConfig(
    private val ctx: ConfigurableApplicationContext
) {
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

    @Bean
    fun jwtSecurityWebFilterChain(
        http: ServerHttpSecurity,
        usernameAuthenticationFilter: AuthenticationWebFilter,
        jwtCookieProvider: JwtCookieProvider,
        refreshTokenManageService: RefreshTokenManageService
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
                authorizeExchange
                    .pathMatchers(HttpMethod.GET, "/actuator/health/readiness").permitAll()
                    .pathMatchers(HttpMethod.GET, "/actuator/health/liveness").permitAll()
                    // Prometheus 스크랩 대상. 이게 없으면 anyExchange().authenticated() 에 걸려
                    // 401 이 되고, 게이트웨이 지표가 전혀 수집되지 않는다(2026-08-13 ~ 미해결이었음).
                    //
                    // ⚠️ 외부 노출 주의. 인그레스가 path: / Prefix 로 모든 경로를 이 게이트웨이로
                    //    보내므로, permitAll 만 하면 사내망에서 https://<host>/actuator/prometheus
                    //    가 열린다. 그래서 ailis-deploy/actuator-deny-ingress.yaml 로 외부 경로를
                    //    막는다. 두 곳이 짝이다 — 한쪽만 있으면 안 된다.
                    //
                    // 노출 내용은 API 엔드포인트 목록·요청량·에러율·JVM 이다. 자격증명은 없다.
                    // management.endpoints.web.exposure.include 가 health,info,prometheus 뿐이라
                    // env / heapdump / configprops 는 애초에 열리지 않는다(ailis-app-config).
                    .pathMatchers(HttpMethod.GET, "/actuator/prometheus").permitAll()
                    .pathMatchers(HttpMethod.GET, "/static/**").permitAll()
                    .pathMatchers(HttpMethod.GET, "/robots.txt").permitAll()

                    // TODO - 검사편람 api url permitAll 설정 [ 임시로 ALL 때려놓음, 성파트장님이 확인하고 수정 예정 ]
                    //
                    // [2026-07 로그인 세션 소실 버그 조사 중 발견한 후속 이슈]
                    // 이 permitAll() 때문에 게이트웨이는 /api/** 요청의 인증 여부를 전혀 판단하지 않고
                    // 무조건 하위 서비스(fo-base/fo-tst/fo-sales-service)로 통과시킨다. 그 결과
                    // "로그인 세션이 무효할 때 어떤 응답이 오는가"가 게이트웨이가 아니라 각 하위 서비스의
                    // 우연한 구현 방식에 따라 완전히 달라지는 상태다. 실제 확인된 3가지 패턴:
                    //   1) NotificationController(공지사항) 등 의도적으로 게스트 접근을 허용하는 API
                    //      → 인증 헤더 없으면 200 + 게스트로 조용히 처리 (의도된 정상 동작)
                    //   2) TstRequestController(TestRequest 화면) 등 @RequestHeader("X-Auth-CustCd")를
                    //      required=false 없이 쓰는 API → 헤더가 없으면 Spring이 자동으로
                    //      400 Bad Request를 던짐. 이건 "인증 실패" 응답이 아니라 단순 파라미터 바인딩
                    //      실패라서, "로그인이 필요합니다" 같은 의미를 전혀 담고 있지 않음.
                    //   3) /api/auth/token/timeleft → 토큰이 손상되면 401 (AuthServiceHandler.tokenTimeleft()
                    //      에서 2026-07에 수정. 원래는 500이었음)
                    // 프론트(ailis-fo-ui의 useApi.ts axios 인터셉터)는 401만 "세션 만료"로 인식해서
                    // 얼럿을 띄우기 때문에, 위 2)번 케이스(TestRequest 등 페이지 이동 중 발생)는 지금
                    // 사용자에게 아무 알림 없이 조용히 실패한다 (화면엔 그냥 빈 데이터/에러 없는 것처럼 보임).
                    //
                    // 왜 지금 안 고쳤나: 근본적으로 고치려면 이 authorizeExchange에서 "로그인 필수 경로"와
                    // "공개 허용 경로"를 명시적으로 나누고, 로그인 필수 경로는 인증 실패 시 게이트웨이가
                    // 직접 401을 내려주도록 바꿔야 한다 (하위 서비스가 우연히 뱉는 에러 코드에 기대면 안 됨).
                    // 이건 전체 FO API를 공개/비공개로 재분류하는 별도 작업이라 범위가 커서 백로그로 남김.
                    // 인터셉터에서 400도 같이 "세션 만료"로 처리하는 임시방편은 검토했으나 기각함 - 400은
                    // 폼 유효성 검증 실패 등 세션과 무관한 이유로도 흔히 발생하는 코드라, 그렇게 하면 멀쩡히
                    // 로그인된 사용자가 입력 실수만 해도 강제 로그아웃되는 새 버그가 생김.
                    // 관련 문서: Obsidian "FO-BO 게이트웨이 로그인 세션 소실 버그 분석 및 수정.md"
                    .pathMatchers(HttpMethod.POST, "/api/**").permitAll()
                    .pathMatchers(HttpMethod.GET, "/api/**").permitAll()
                    .pathMatchers(HttpMethod.DELETE, "/api/**").permitAll()
                    .pathMatchers(HttpMethod.PUT, "/api/**").permitAll()
                    .pathMatchers(HttpMethod.PATCH, "/api/**").permitAll()
                    
                    .anyExchange().authenticated()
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
        if (path == "/api/auth/login") {
            return@mono chain.filter(exchange).awaitFirstOrNull()
        }

        val tokens = resolveTokens(exchange.request)

        // 알수없는 간헐적으로 발생하는 JsonParsing 오류 발생으로 인해 추가 (로그인시 간헐적 발생.. 원인을 못찾는 중)
        if (tokens.accessToken.isEmpty() && tokens.refreshToken.isEmpty()) {
            log.debug { "Token is empty. Proceeding without authentication." }
            return@mono chain.filter(exchange).awaitFirstOrNull()
        }

        if (jwtProvider.validateToken(tokens.accessToken)) {
            // JWT 파싱만 try로 감싼다 - 이 아래 chain.filter(mutatedExchange)는 실제 백엔드 프록시 호출까지 포함하므로,
            // 여기서 발생하는 다운스트림 오류(예: 특정 서비스 연결 실패)가 "토큰 무효"로 오인되어 정상 세션 쿠키가
            // 삭제되는 일이 없도록 범위를 분리한다.
            val authentication = try {
                jwtProvider.getAuthentication(tokens.accessToken)
            } catch (e: Exception) {
                log.warn { "Invalid access token, clearing cookies: ${e.message}" }
                jwtProvider.clearAuthCookies(exchange.response)
                return@mono chain.filter(exchange).awaitFirstOrNull()
            }
            // authentication 전체를 찍으면 Details(LoginUserDetails)와 principal(User) 양쪽에서
            // 권한 목록 등이 중복 출력된다. 식별에 필요한 userId만 남긴다.
            // (토큰 원문은 AbstractAuthenticationToken.toString()이 Credentials=[PROTECTED]로 가려준다)
            log.info { "Access Token is valid. userId=${authentication.name}" }
            val authUser = (authentication.details as LoginUserDetails).authUser
            val mutatedExchange = exchange.mutate().request(
                exchange.request.mutate()
                    .header("X-Auth-UserId", authUser.userId)
                    .header("X-Auth-CustCd", authUser.custCd)
                    .header("X-Auth-FrgnAcctYn", authUser.frgnAcctYn.toString())
                    .build()
            ).build()
            return@mono chain.filter(mutatedExchange)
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
                refreshTokenManageService.refreshAuthToken((authentication.details as LoginUserDetails).authUser.userId, tokens.refreshToken) {
                    jwtProvider.createToken {
                        // LoginUserDetails 전체에는 고객코드·권한 목록이 들어 있으므로 userId만 남긴다.
                        // 로그가 authUser를 참조하도록 캐스팅을 로그 앞으로 옮겼다(부작용 없음).
                        val authUser = (authentication.details as LoginUserDetails).authUser
                        log.debug { "Creating token for member: userId=${authUser.userId}" }
                        Jwts.claims().setSubject(authUser.userId).apply {
                            this["userId"] = authUser.userId.toString()
                            this["custCd"] = authUser.custCd
                            this["roleCodes"] = authUser.roleCodes.joinToString(",")
                            this["authorities"] = authUser.authorities.joinToString(",")
                            this["frgnAcctYn"] = authUser.frgnAcctYn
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
            val refreshAuthUser = (authentication.details as LoginUserDetails).authUser
            val mutateRequest = exchange.request.mutate()
                .header("Cookie", cookieStr)
                .header("X-Auth-UserId", refreshAuthUser.userId)
                .header("X-Auth-CustCd", refreshAuthUser.custCd)
                .header("X-Auth-FrgnAcctYn", refreshAuthUser.frgnAcctYn.toString())
                .build()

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
        val authUser = AuthenticationUser().jwtAuthenticationUserByJwtClaims(claims)
        val principal = User(authUser.userId, "", authUser.authorities.map { SimpleGrantedAuthority(it) })
        val userToken = UsernamePasswordAuthenticationToken(
            principal,
            token,
            principal.authorities
        )
        userToken.details = LoginUserDetails(authUser)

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