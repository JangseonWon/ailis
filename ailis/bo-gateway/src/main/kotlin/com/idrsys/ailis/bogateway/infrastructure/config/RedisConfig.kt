package com.idrsys.ailis.bogateway.infrastructure.config

import io.lettuce.core.ReadFrom
import org.redisson.Redisson
import org.redisson.api.RedissonClient
import org.redisson.api.RedissonReactiveClient
import org.redisson.config.Config
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory
import org.springframework.data.redis.connection.RedisStaticMasterReplicaConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.core.ReactiveRedisOperations
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer
import org.springframework.util.StringUtils


@Configuration
@EnableConfigurationProperties(RedisConfig.RedisInfo::class)
class RedisConfig(private val redisInfo: RedisInfo) {
    @Bean
    @Primary
    fun connectionFactory(): ReactiveRedisConnectionFactory {
        val clientConfig = LettuceClientConfiguration.builder()
            .readFrom(ReadFrom.REPLICA_PREFERRED)
            .build()

        val redisConfig = RedisStaticMasterReplicaConfiguration(redisInfo.master.host, redisInfo.master.port)
        for (redisSlaveProp in redisInfo.slaves) {
            redisConfig.addNode(redisSlaveProp.host, redisSlaveProp.port)
        }

        if (StringUtils.hasLength(redisInfo.passwd)) {
            redisConfig.setPassword(redisInfo.passwd)
        }

        return LettuceConnectionFactory(redisConfig, clientConfig)
    }

    @Bean
    fun redisOperations(connectionFactory: ReactiveRedisConnectionFactory): ReactiveRedisOperations<String, Any> {
        val serializer: Jackson2JsonRedisSerializer<Any> = Jackson2JsonRedisSerializer(Any::class.java)
        val builder = RedisSerializationContext
            .newSerializationContext<String, Any>(StringRedisSerializer())

        val context: RedisSerializationContext<String, Any> = builder.value(serializer).hashValue(serializer)
            .hashKey(serializer).build()

        return ReactiveRedisTemplate(connectionFactory, context)
    }

    /*
     RedissonClient bean을 생성하지 않으면 RedissonAutoConfiguration에서 자동으로 생성.
     Custom한 설정정보(spring.redis.*를 사용하지 않고 redis.* 사용 중)는 RedissonAutoConfiguration에서 인식하지 못하므로 RedissonClient를 생성해주고,
     RedissonReactiveClient bean은 redissonClient.reactive()로 생성해서 해결. Gemini에 물어보니 이 방법을 권장함.
     다른 참고자료는 https://velog.io/@jkh9615/Redisson%EA%B3%BC-ReaciveRedissonClient-%EC%9D%B4%EC%8A%88
     */
    @Bean(destroyMethod = "shutdown")
    fun redissonClient(): RedissonClient =
        Config().run {
            this.useMasterSlaveServers().masterAddress = "redis://${redisInfo.master.host}:${redisInfo.master.port}"
            this.useMasterSlaveServers().slaveAddresses = redisInfo.slaves.map {
                "redis://${it.host}:${it.port}"
            }.toSet()

            this.useMasterSlaveServers().password = redisInfo.passwd
            Redisson.create(this)
        }

    @Bean
    fun redissonReactiveClient(redisson: RedissonClient): RedissonReactiveClient = redisson.reactive()

    @ConfigurationProperties(prefix = "redis")
    data class RedisInfo(val passwd: String, val master: RedisServerInfo, val slaves: List<RedisServerInfo>)

    class RedisServerInfo(val host: String, val port: Int)
}
