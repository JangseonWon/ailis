package com.idrsys.ailis.fogateway.adapter.external

import com.idrsys.web.jwt.JwtProvider.Tokens
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.withContext
import org.redisson.api.RedissonReactiveClient
import org.springframework.core.env.Environment
import org.springframework.data.redis.core.ReactiveRedisOperations
import org.springframework.stereotype.Component
import java.security.SecureRandom
import java.time.Duration
import java.util.concurrent.TimeUnit

@Component
class RedisTokenRepository(
    private val redissonReactiveClient: RedissonReactiveClient,
    private val reactiveRedisOperations: ReactiveRedisOperations<String, Any>,
    private val environment: Environment,
) {
    private val log = KotlinLogging.logger {}
    private val random = SecureRandom()
    private val profile = environment.activeProfiles.first()

    companion object {
        private const val KEY_PREFIX = "ailis-fo"
    }

    // AccessToken이 만료되어 RefreshToken을 사용해 새로운 AccessToken/RefreshToken을 발급하는 로직. 기존 RefreshToken은 사용 count값을 올림으로써 다시 사용되지 않도록 처리.
    suspend fun refreshAuthToken(userId: String, refreshToken: String, tokenCreator: () -> Tokens): Tokens {
        val uniqueId = random.nextLong()
        val resourceId = "${KEY_PREFIX}:${profile}:issuetoken:$userId:$refreshToken"

        // resourceId에는 refresh token 원문이 포함되어 있어 로그·예외 메시지에 그대로 쓸 수 없다.
        // Redis 키 구조(재사용 카운트 공유, 동시요청 공유, 분산 락)는 의도된 설계이므로 그대로 두고,
        // 외부로 나가는 문자열에는 토큰을 제외한 식별자만 사용한다.
        // 특히 아래 예외 메시지들은 catch 블록의 log.error와 호출측 log.warn으로 흘러가므로
        // 로그 레벨과 무관하게 노출된다.
        val logId = "${KEY_PREFIX}:${profile}:issuetoken:$userId"

        // Lock 객체 획득. 실제로 Lock이 걸리는 것은 아니므로 try finally 안에 있을 필요없음
        val lock = redissonReactiveClient.getLock(resourceId)

        // 실제로 Lock을 획득하려고 시도. 10초동안 대기하고 10초가 지날때까지 Lock을 획득하지 못하면 false 리턴
        check(lock.tryLock(10, 1, TimeUnit.SECONDS, uniqueId).awaitSingle()) {
            // 락 획득 실패 처리 (예: 예외 던지기, 재시도 등)
            log.debug { "Failed to acquire reactive lock for resource: $logId" }
            "Failed to acquire reactive lock for resource: $logId"
        }

        // Lock 획득에 성공했을 때 실행되는 블럭이므로 try finally로 감싸서 실행 후 반드시 lock을 해제해준다.
        try {
            // 보호된 리소스에 대한 비동기 작업 수행
            log.debug { "Reactive Lock acquired for resource: $logId" }
            val newTokenKey = "${KEY_PREFIX}:${profile}:newtoken:$userId:$refreshToken"
            val issuedRefreshTokenKey = "${KEY_PREFIX}:${profile}:issuedRefreshtoken:$refreshToken"

            val values = reactiveRedisOperations.opsForValue()
            if (reactiveRedisOperations.hasKey(newTokenKey).awaitSingle()) {
                // 최초 lock 획득자가 아닌 경우 : "${KEY_PREFIX}:refreshToken:newtoken"키로 새로 발급된 token이 있으므로 최초 lock 획득자가 아님. 최초 획득자가 생성한 토큰를 리턴
                val mapTokens = values.get(newTokenKey).awaitSingle() as Map<String, String>
                return Tokens(mapTokens["accessToken"], mapTokens["refreshToken"])
            } else {
                // 최초 lock 획득자인 경우 : 기존 refreshToken이 유효하면 새로운 토큰을 발급하고 같은 사용자ID로 동시에 요청이 발생하여 refrshToken으로 재발급받으려는 thread와 공유
                if (reactiveRedisOperations.hasKey(issuedRefreshTokenKey).awaitSingle()) {
                    val refreshedCount = values.get(issuedRefreshTokenKey).awaitSingle() as Int
                    if (refreshedCount <= 0) {
                        values.increment(issuedRefreshTokenKey).awaitSingle()
                        val reissuedToken = tokenCreator()
                        val mapTokens = mapOf(
                            "accessToken" to reissuedToken.accessToken,
                            "refreshToken" to reissuedToken.refreshToken,
                        )

                        // 새로 발급받은 토큰을 저장. 여기서 저장은 동시에 호출된 여러 api에 대한 thread들이 같이 공유하는 용도이기 때문에 ttl 값을 5초만 할당.
                        if (values.set(newTokenKey, mapTokens, Duration.ofSeconds(5)).awaitSingle())
                            return reissuedToken
                        else {
                            throw IllegalStateException("새로 발급된 토큰을 공유하려는 시도가 실패하였습니다: $logId")
                        }
                    }
                }

                throw IllegalStateException("RefreshToken이 유효하지 않습니다.: $logId")
            }
        } catch(ex: Exception) {
            log.error { ex.stackTraceToString() }
            throw ex
        } finally {
            withContext(NonCancellable) {
                lock.unlock(uniqueId).awaitSingleOrNull()
                log.debug { "Reactive Lock released for resource: $logId" }
            }
        }
    }

    suspend fun saveToken(tokens: Tokens, refreshTokenValidTimeSeconds: Long) {
        val issuedRefreshTokenKey = "${KEY_PREFIX}:${profile}:issuedRefreshtoken:${tokens.refreshToken}"
        if (!reactiveRedisOperations.hasKey(issuedRefreshTokenKey).awaitSingle()) {
            val values = reactiveRedisOperations.opsForValue()
            values.set(issuedRefreshTokenKey, 0, Duration.ofSeconds(refreshTokenValidTimeSeconds)).awaitSingle()
        }
    }
}
