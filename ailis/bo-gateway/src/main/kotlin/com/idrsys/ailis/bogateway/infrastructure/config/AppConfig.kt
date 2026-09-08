package com.idrsys.ailis.bogateway.infrastructure.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.bogateway.domain.enums.LoginErrCode
import com.idrsys.ailis.bogateway.domain.enums.UserStatEnum
import com.idrsys.ailis.bogateway.infrastructure.dto.AdminLoginReq
import com.idrsys.ailis.bogateway.infrastructure.dto.IncrementLoginFailedCnt
import com.idrsys.ailis.bogateway.infrastructure.dto.LoginAdmin
import com.idrsys.ailis.bogateway.infrastructure.security.LoginFailureHandler
import com.idrsys.ailis.bogateway.infrastructure.security.LoginSuccessHandler
import com.idrsys.event.config.EnableCommOnKafkaProducer
import com.idrsys.event.config.EnableCommonKafkaConsumer
import com.idrsys.event.kafka.producer.ReactiveEventProducer
import com.idrsys.security.authentication.UsernameAuthenticationManager
import com.idrsys.web.exception.UserDefinedException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.mono
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.HttpMethod
import org.springframework.http.codec.LoggingCodecSupport
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.ReactiveAuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.userdetails.ReactiveUserDetailsService
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.DelegatingPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.server.authentication.AuthenticationWebFilter
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatcher
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers
import org.springframework.web.reactive.function.client.ExchangeFilterFunction
import org.springframework.web.reactive.function.client.ExchangeStrategies
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono

@Configuration
@EnableCommOnKafkaProducer
// 권한 변경 이벤트(resource.changed) 수신용. 이 애노테이션이 없으면 ConsumerTemplate 빈이
// 생성되지 않아 AuthzEventConsumer 가 WARN 만 남기고 갱신 트리거가 조용히 비활성화된다.
@EnableCommonKafkaConsumer
@EnableConfigurationProperties(value = [AppConfig.ServiceEndpointList::class, AppConfig.SupersetEndpoint::class])
class AppConfig(
    private val loginSuccessHandler: LoginSuccessHandler,
    private val loginFailureHandler: LoginFailureHandler
) {
    private val log = KotlinLogging.logger {}

    @ConfigurationProperties(prefix = "uri")
    data class ServiceEndpointList(val services: List<ServiceUri>)

    data class ServiceUri(val name: String, val endPoint: String)

    @ConfigurationProperties(prefix = "superset")
    data class SupersetEndpoint(val url: String, val admin: Map<String, String>, val user: Map<String, String>)

    private val usernameLoginReqUrl: String = "/api/auth/adminLogin"

    companion object {
        private const val PWD_WRONG_LIMIT = 5
        private const val ROUTING_KEY = "login.admin.failedpwd"
    }
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        val encodingId = "bcrypt"
        val encoders = mapOf(
            encodingId to BCryptPasswordEncoder()
        )

        return DelegatingPasswordEncoder(encodingId, encoders)
    }

    @Bean
    @Primary
    fun usernameAuthenticationManager(userDetailsService: ReactiveUserDetailsService, passwordEncoder: PasswordEncoder): UsernameAuthenticationManager =
        UsernameAuthenticationManager(userDetailsService) { userDetail: UserDetails, authToken: UsernamePasswordAuthenticationToken ->
            val loginAdmin = userDetail as LoginAdmin
            // Login 사용자 체크 사항 :
            //  - 로그인 실패 횟수 5회 이상 여부(login_fail_num < 5)
            //  - 비밀번호 불일치
            //  - 로그인 가능 여부(login_poss_yn == Y)
            //  - 사용자 상태가 재직(user_stat == ES_CW)
            when {
                // 비밀번호 오류 횟 수 초과
                loginAdmin.loginFailNum >= PWD_WRONG_LIMIT -> Mono.error(UserDefinedException(LoginErrCode.PWD_EXCEED_LIMIT.code, LoginErrCode.PWD_EXCEED_LIMIT.msg))

                // 비밀번호 불일치
                !passwordEncoder.matches(authToken.credentials.toString(), loginAdmin.password) -> mono {
                    // 비밀번호 오류 횟수 update 요청
                    val incFailedCnt = IncrementLoginFailedCnt(loginAdmin.authAdmin.adminId)
                    try {
                        ReactiveEventProducer.coPubEvent(ROUTING_KEY, null, incFailedCnt)
                        log.debug { "Admin pwd failed count increment published: ${loginAdmin.authAdmin.adminId}" }
                    } catch (error: Exception) {
                        log.warn { "Failed to publish login log: ${error.message}" }
                    }

                    throw UserDefinedException(
                        LoginErrCode.ID_PWD_FAIL.code,
                        LoginErrCode.ID_PWD_FAIL.msg.format(loginAdmin.loginFailNum + 1, PWD_WRONG_LIMIT)
                    )
                }

                // 로그인가능여부 false
                !loginAdmin.loginPossYn -> Mono.error(UserDefinedException(LoginErrCode.LOGIN_POSS_FAIL.code, LoginErrCode.LOGIN_POSS_FAIL.msg))

                // 임직원상태 != 재직
                loginAdmin.userStat != UserStatEnum.ES_CW -> Mono.error(UserDefinedException(LoginErrCode.USER_STAT_FAIL.code, LoginErrCode.USER_STAT_FAIL.msg))

                else -> Mono.just(loginAdmin)
            }
        }

    @Bean
    @Qualifier("usernameAuthenticationFilter")
    fun usernameAuthenticationFilter(usernameAuthenticationManager: UsernameAuthenticationManager, mapper: ObjectMapper): AuthenticationWebFilter =
        authenticationFilter(usernameAuthenticationManager, ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, usernameLoginReqUrl)) { exchange ->
            Mono.justOrEmpty(exchange)
                .flatMap {
                    DataBufferUtils.join(it.request.body)
                        .map { dataBuffer ->
                            val reqStr = dataBuffer.asInputStream().bufferedReader().use { it.readText() }
                            // 요청 본문 원문에는 평문 비밀번호가 들어 있으므로 절대 찍지 않는다.
                            // 이 로그의 목적은 아래 readValue 파싱 실패 진단이므로, 본문을 수신했는지와
                            // 크기만 남기면 충분하다.
                            log.debug { "admin login request received: ${reqStr.length} chars" }
                            val req = mapper.readValue(reqStr, AdminLoginReq::class.java)
                            req
                        }
                }
                // AdminLoginReq는 data class라 toString에 passwd가 그대로 들어간다. adminId만 남긴다.
                .doOnNext { log.debug { "Login user : adminId=${it.adminId}" } }
                .switchIfEmpty(Mono.error(BadCredentialsException("err01")))
                .map {
                    val authReqToken = UsernamePasswordAuthenticationToken(it.adminId, it.passwd)
                    authReqToken.details = it
                    authReqToken
                }
        }

    private fun authenticationFilter(
        authenticationManager: ReactiveAuthenticationManager,
        reqAuthenticationMatcher: ServerWebExchangeMatcher,
        authenticationConverter: (exchange: ServerWebExchange) -> Mono<Authentication>
    ): AuthenticationWebFilter {
        val webFilter = AuthenticationWebFilter(authenticationManager)

        webFilter.setServerAuthenticationConverter(authenticationConverter)
        webFilter.setRequiresAuthenticationMatcher(reqAuthenticationMatcher)

        webFilter.setAuthenticationSuccessHandler(loginSuccessHandler)
        webFilter.setAuthenticationFailureHandler(loginFailureHandler)

        return webFilter
    }

    @Bean
    fun webClient(): WebClient {
        // https://medium.com/@odysseymoon/spring-webclient-%EC%82%AC%EC%9A%A9%EB%B2%95-5f92d295edc0 참고
        val exchangeStrategies: ExchangeStrategies = ExchangeStrategies.builder()
            .codecs {
                // Spring WebFlux에서는 어플리케이션 메모리 문제를 피하기 위해 codec 처리를 위한 in-memory buffer 값이 256KB로 기본 설정되어 있음
                // 이로 인해 256KB 보다 큰 http 메시지 처리 시 DataBufferLimitException 에러 발생하는데, 이를 방지하기 위해 아래에서 10M로 값을 늘려
                    configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024 * 10)
            }
            .build()

        // form data와 header 정보는 민감한 정보를 포함하고 있기 때문에, 기본 WebClient 설정에서는 로그에서 확인할 수 없음
        // 개발 진행 시 Request/Response 정보를 상세히 확인하기 위해 ExchangeStrategies를 통해 enableLoggingRequestDeatils를 true로 설정해주고
        // 개발 profile에 대한 yaml 설정에 로깅레벨을 debug로 설정해주면 확인 가능하다고 함
        // loggin:
        //   level:
        //     org.springframework.web.reactive.function.client.ExchangeFunctions: DEBUG
        exchangeStrategies
            .messageWriters().stream()
            .filter { it is LoggingCodecSupport }
            .forEach { (it as LoggingCodecSupport).isEnableLoggingRequestDetails = true }

        return WebClient.builder()
            .exchangeStrategies(exchangeStrategies)
            .filter(
                // Request 데이터에 대한 조작을 하거나 추가 작업을 하기 위해 설정
                ExchangeFilterFunction.ofRequestProcessor {
                    log.debug { "Request: ${it.method()} ${it.url()}" }
                    it.headers().forEach { name, values ->
                        values.forEach { value -> log.debug { "${name} : ${value}" } }
                    }
                    Mono.just(it)
                }
            )
            .filter(
                // Response 데이터에 대한 조작을 하거나 추가 작업을 하기 위해 설정
                ExchangeFilterFunction.ofResponseProcessor {
                    it.headers().asHttpHeaders().forEach {
                            name, values -> values.forEach { value -> log.debug { "${name} : ${value}" } }
                    }
                    Mono.just(it)
                }
            )
            .defaultHeader("user-agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_14_6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/78.0.3904.87 Safari/537.3")
            .build()
    }
}
