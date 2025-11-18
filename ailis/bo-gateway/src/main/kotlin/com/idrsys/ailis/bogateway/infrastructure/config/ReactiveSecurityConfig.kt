package com.idrsys.ailis.bogateway.infrastructure.config

import com.idrsys.ailis.bogateway.infrastructure.dto.AuthenticationAdmin
import com.idrsys.ailis.bogateway.infrastructure.dto.LoginAdmin
import com.idrsys.ailis.bogateway.infrastructure.dto.ResourceAuthority
import com.idrsys.ailis.bogateway.infrastructure.service.RefreshTokenManageService
import com.idrsys.ailis.bogateway.infrastructure.service.ResourceConfigService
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
        refreshTokenManageService: RefreshTokenManageService,
        resourceConfigService: ResourceConfigService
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

                mono {
                    listOf(
                        ResourceAuthority("/actuator/health/readiness", HttpMethod.GET, 3, setOf("ALL")),
                        ResourceAuthority("/actuator/health/liveness", HttpMethod.GET, 3, setOf("ALL")),
                        ResourceAuthority("/static/**", HttpMethod.GET, 1, setOf("ALL")),
                        ResourceAuthority("/robots.txt", HttpMethod.GET, 1, setOf("ALL")),
                    ) + resourceConfigService.getResourceAuthorityList("API")
                }.onErrorResume {
                    ctx.close()     // 권한정보 조회 실패 시 프로그램을 종료하여 권한정보가 없는 gw application이 배포되지 않도록 한다.
                    Mono.error(RuntimeException("권한정보 조회 실패. BO API GW 종료!!!"))
                }.doFinally {
                    authorizeExchange.anyExchange().authenticated()
                }.subscribe { resourceList ->
                    resourceList.forEach { resource ->
                        if (resource.authorities.contains("ALL")) {
                            log.debug { "Url : ${resource.resourceUrl}, Permit-All" }
                            if (resource.method != null) {
                                authorizeExchange.pathMatchers(resource.method, resource.resourceUrl).permitAll()
                            } else {
                                authorizeExchange.pathMatchers(resource.resourceUrl).permitAll()
                            }
                        } else {
                            log.debug { "Url : ${resource.resourceUrl}, authorities: ${resource.authorities}" }
                            if (resource.method != null) {
                                authorizeExchange.pathMatchers(resource.method, resource.resourceUrl)
                                    .hasAnyAuthority(*resource.authorities.toTypedArray())
                            } else {
                                authorizeExchange.pathMatchers(resource.resourceUrl)
                                    .hasAnyAuthority(*resource.authorities.toTypedArray())
                            }
                        }
                    }
                }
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
        val tokens = resolveTokens(exchange.request)

        // 알수없는 간헐적으로 발생하는 JsonParsing 오류 발생으로 인해 추가 (로그인시 간헐적 발생.. 원인을 못찾는 중)
        if (tokens.accessToken.isEmpty() && tokens.refreshToken.isEmpty()) {
            log.debug { "Token is empty. Proceeding without authentication." }
            return@mono chain.filter(exchange).awaitFirstOrNull()
        }

        if (jwtProvider.validateToken(tokens.accessToken)) {
            val authentication = jwtProvider.getAuthentication(tokens.accessToken)
            log.info { "Access Token is valid. Proceeding with authentication: ${authentication}" }
            return@mono chain.filter(exchange)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication)).awaitFirstOrNull()
        }
        // accessToken 만료 && refreshToken 유효 => 토큰 재발급
        else if (jwtProvider.validateToken(tokens.refreshToken)) {
            log.debug { ">>>>>>> Refresh token: path - ${exchange.request.path}, old token - ${tokens.accessToken}, ${tokens.refreshToken}" }
            val authentication = jwtProvider.getAuthentication(tokens.refreshToken)

            val nwTokens = refreshTokenManageService.refreshAuthToken((authentication.details as LoginAdmin).authAdmin.adminId, tokens.refreshToken) {
                jwtProvider.createToken {
                    log.debug { "Creating token for member: authentication.details=${authentication.details}" }
                    val authUser = (authentication.details as LoginAdmin).authAdmin
                    Jwts.claims().setSubject(authUser.email).apply {
                        this["adminId"] = authUser.adminId.toString()
                        this["email"] = authUser.email
                        this["userStat"] = authUser.userStat
                        this["roleCodes"] = authUser.roleCodes.joinToString(",")
                        this["authorities"] = authUser.authorities.joinToString(",")
                    }
                }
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
        return@mono chain.filter(exchange).awaitFirstOrNull()
    }

    /** @@@ 기존로직과 달라진 부분!! */
    private fun resolveTokens(request: ServerHttpRequest): Tokens {
        val accessToken = request.cookies[JwtProvider.accessTokenKey]?.firstOrNull()?.value ?: ""
        val refreshToken = request.cookies[JwtProvider.refreshTokenKey]?.firstOrNull()?.value ?: ""
        log.debug { "Resolved Tokens - Access Token: ${accessToken}, Refresh Token: ${refreshToken}" }

        return Tokens(accessToken, refreshToken)
    }
}

@Component
class JwtCookieProvider(private val jwtProvider: JwtProvider, private val refreshTokenManageService: RefreshTokenManageService) : JwtProvider by jwtProvider {
    private val log = KotlinLogging.logger {}

    fun getAuthentication(token: String): Authentication {
        val claims = jwtProvider.getClaim(token)
        val authUser = AuthenticationAdmin().jwtAuthenticationUserByJwtClaims(claims)
        val principal = User(claims.subject, "", authUser.authorities.map { SimpleGrantedAuthority(it) })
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
